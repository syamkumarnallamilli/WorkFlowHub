import { ApiError } from "./error";
import type { ApiErrorResponse } from "./types";
import { session } from "@/lib/auth/session";
import type { AuthResponse } from "@/features/auth/types";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

type Primitive = string | number | boolean | null | undefined;

export interface RequestOptions {
  method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
  body?: unknown;
  query?: Record<string, Primitive>;
  signal?: AbortSignal;
  headers?: Record<string, string>;
  /** Attach the access token and refresh once on 401. Default true. */
  auth?: boolean;
}

/**
 * Endpoints that authenticate through the HttpOnly refresh cookie. The backend
 * enforces CSRF only on these (see SecurityConfig), so only they need the token.
 */
const CSRF_PROTECTED_PATHS = ["/api/auth/refresh", "/api/auth/logout"];

let csrf: { headerName: string; token: string } | null = null;

async function loadCsrfToken(force = false) {
  if (csrf && !force) return csrf;

  const response = await fetch(`${API_BASE_URL}/api/csrf`, {
    credentials: "include",
  });

  if (!response.ok) {
    throw new ApiError("Unable to start a secure session.", {
      status: response.status,
      code: "CSRF_UNAVAILABLE",
    });
  }

  const payload = (await response.json()) as {
    headerName?: string;
    token: string;
  };

  csrf = {
    headerName: payload.headerName ?? "X-XSRF-TOKEN",
    token: payload.token,
  };
  return csrf;
}

function buildUrl(endpoint: string, query?: RequestOptions["query"]) {
  const url = new URL(endpoint, API_BASE_URL);
  if (query) {
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== null && value !== "") {
        url.searchParams.set(key, String(value));
      }
    }
  }
  return url.toString();
}

async function send(
  endpoint: string,
  options: RequestOptions,
  accessToken: string | null,
): Promise<Response> {
  const method = options.method ?? "GET";
  const needsCsrf =
    method !== "GET" && CSRF_PROTECTED_PATHS.includes(endpoint);

  const execute = async (forceCsrf: boolean) => {
    const headers: Record<string, string> = { ...options.headers };

    if (options.body !== undefined) {
      headers["Content-Type"] = "application/json";
    }
    if (accessToken) {
      headers.Authorization = `Bearer ${accessToken}`;
    }
    if (needsCsrf) {
      const token = await loadCsrfToken(forceCsrf);
      headers[token.headerName] = token.token;
    }

    return fetch(buildUrl(endpoint, options.query), {
      method,
      headers,
      credentials: "include",
      signal: options.signal,
      body:
        options.body !== undefined
          ? JSON.stringify(options.body)
          : undefined,
    });
  };

  const response = await execute(false);

  // A stale CSRF token is rejected with 403: fetch a fresh one and retry once.
  if (needsCsrf && response.status === 403) {
    return execute(true);
  }

  return response;
}

async function toApiError(response: Response): Promise<ApiError> {
  let payload: Partial<ApiErrorResponse> | null = null;

  try {
    payload = (await response.json()) as Partial<ApiErrorResponse>;
  } catch {
    payload = null;
  }

  const fallback: Record<number, string> = {
    401: "Your session has expired. Please sign in again.",
    403: "You do not have permission to do this.",
    404: "We could not find what you were looking for.",
    409: "This conflicts with the current state. Refresh and try again.",
  };

  return new ApiError(
    payload?.message ??
      fallback[response.status] ??
      "Something went wrong. Please try again.",
    {
      status: response.status,
      code: payload?.code ?? "HTTP_ERROR",
      fieldErrors: payload?.fieldErrors ?? null,
    },
  );
}

// ---------------------------------------------------------------------------
// Session refresh (single-flight)
// ---------------------------------------------------------------------------

let refreshInFlight: Promise<boolean> | null = null;

/**
 * Refresh answers with a USER-level token (no organization). If an
 * organization was active, select it again so the new token carries the
 * tenant context. Backend re-validates the membership on that call.
 */
async function performRefresh(): Promise<boolean> {
  try {
    const refreshResponse = await send(
      "/api/auth/refresh",
      { method: "POST" },
      null,
    );

    if (!refreshResponse.ok) {
      session.clear();
      return false;
    }

    let auth = (await refreshResponse.json()) as AuthResponse;
    if (!auth.accessToken) {
      session.clear();
      return false;
    }

    const organizations = auth.organizations ?? [];
    const rememberedId = session.getRememberedOrganizationId();
    let activeOrganizationId: number | null = null;

    if (
      rememberedId !== null &&
      organizations.some((o) => o.organizationId === rememberedId)
    ) {
      const selectResponse = await send(
        `/api/auth/organizations/${rememberedId}/select`,
        { method: "POST" },
        auth.accessToken,
      );

      if (selectResponse.ok) {
        auth = (await selectResponse.json()) as AuthResponse;
        activeOrganizationId = rememberedId;
      }
    }

    session.setAuthenticated({
      accessToken: auth.accessToken as string,
      user: auth.user,
      organizations: auth.organizations ?? organizations,
      activeOrganizationId,
    });
    return true;
  } catch {
    session.clear();
    return false;
  }
}

export function refreshSession(): Promise<boolean> {
  if (!refreshInFlight) {
    refreshInFlight = performRefresh().finally(() => {
      refreshInFlight = null;
    });
  }
  return refreshInFlight;
}

/** Called once on application start to restore a session from the refresh cookie. */
export async function restoreSession(): Promise<boolean> {
  const restored = await refreshSession();
  if (!restored) session.markAnonymous();
  return restored;
}

// ---------------------------------------------------------------------------
// Public client
// ---------------------------------------------------------------------------

export async function apiClient<T>(
  endpoint: string,
  options: RequestOptions = {},
): Promise<T> {
  const useAuth = options.auth !== false;

  let response = await send(
    endpoint,
    options,
    useAuth ? session.getAccessToken() : null,
  );

  // Expired/missing access token: refresh once, then retry the original call.
  if (response.status === 401 && useAuth) {
    const refreshed = await refreshSession();
    if (refreshed) {
      response = await send(endpoint, options, session.getAccessToken());
    }
  }

  if (!response.ok) {
    throw await toApiError(response);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}
