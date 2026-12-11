import { beforeEach, describe, expect, it, vi } from "vitest";
import { apiClient } from "./Client";
import { ApiError } from "./error";
import { session } from "@/lib/auth/session";

const user = {
  id: 1, email: "a@b.co", firstName: "A", lastName: null,
  username: "a_b", emailVerified: true, platformRole: "USER",
};
const json = (status: number, body?: unknown) =>
  new Response(body === undefined ? null : JSON.stringify(body), { status });

const fetchMock = vi.fn();

beforeEach(() => {
  fetchMock.mockReset();
  vi.stubGlobal("fetch", fetchMock);
  session.clear();
  session.setAuthenticated({ accessToken: "old", user, organizations: [], activeOrganizationId: null });
});

describe("apiClient", () => {
  it("returns the bare DTO (no envelope) and sends the bearer token", async () => {
    fetchMock.mockResolvedValueOnce(json(200, { id: 7 }));
    const result = await apiClient<{ id: number }>("/api/projects");
    expect(result).toEqual({ id: 7 });
    const init = fetchMock.mock.calls[0][1] as RequestInit;
    expect((init.headers as Record<string, string>).Authorization).toBe("Bearer old");
  });

  it("returns undefined for 204", async () => {
    fetchMock.mockResolvedValueOnce(json(204));
    expect(await apiClient<void>("/x", { method: "DELETE" })).toBeUndefined();
  });

  it("maps backend errors including fieldErrors map", async () => {
    fetchMock.mockResolvedValueOnce(
      json(400, { success: false, code: "VALIDATION_ERROR", message: "Request validation failed", fieldErrors: { email: "Invalid email address" } }),
    );
    const err = (await apiClient("/x", { method: "POST", body: {}, auth: false }).catch((e: unknown) => e)) as ApiError;
    expect(err).toBeInstanceOf(ApiError);
    expect(err.status).toBe(400);
    expect(err.fieldErrors.email).toBe("Invalid email address");
  });

  it("refreshes once on 401 then retries with the new token", async () => {
    fetchMock
      .mockResolvedValueOnce(json(401))                                    // original
      .mockResolvedValueOnce(json(200, { token: "csrf", headerName: "X-XSRF-TOKEN" })) // csrf
      .mockResolvedValueOnce(json(200, { accessToken: "new", user, organizations: [] })) // refresh
      .mockResolvedValueOnce(json(200, { ok: true }));                     // retry
    const result = await apiClient<{ ok: boolean }>("/api/tasks");
    expect(result).toEqual({ ok: true });
    const refreshInit = fetchMock.mock.calls[2][1] as RequestInit;
    expect((refreshInit.headers as Record<string, string>)["X-XSRF-TOKEN"]).toBe("csrf");
    const retryInit = fetchMock.mock.calls[3][1] as RequestInit;
    expect((retryInit.headers as Record<string, string>).Authorization).toBe("Bearer new");
  });

  it("shares one refresh between concurrent 401s", async () => {
    let refreshCalls = 0;
    fetchMock.mockImplementation(async (url: string, init: RequestInit) => {
      if (url.endsWith("/api/csrf")) return json(200, { token: "c" });
      if (url.endsWith("/api/auth/refresh")) {
        refreshCalls++;
        return json(200, { accessToken: "new", user, organizations: [] });
      }
      const auth = (init.headers as Record<string, string>).Authorization;
      return auth === "Bearer new" ? json(200, { ok: 1 }) : json(401);
    });
    await Promise.all([apiClient("/a"), apiClient("/b"), apiClient("/c")]);
    expect(refreshCalls).toBe(1);
  });

  it("clears the session and throws 401 when refresh fails", async () => {
    fetchMock.mockImplementation(async (url: string) => {
      if (url.endsWith("/api/csrf")) return json(200, { token: "c" });
      return json(401);
    });
    const err = (await apiClient("/api/tasks").catch((e: unknown) => e)) as ApiError;
    expect(err.status).toBe(401);
    expect(session.getState().status).toBe("anonymous");
    expect(session.getState().accessToken).toBeNull();
  });

  it("does not try to refresh for auth:false calls (e.g. wrong password)", async () => {
    fetchMock.mockResolvedValueOnce(json(401, { success: false, code: "INVALID_CREDENTIALS", message: "Invalid email or password", fieldErrors: null }));
    const err = (await apiClient("/api/auth/login", { method: "POST", body: {}, auth: false }).catch((e: unknown) => e)) as ApiError;
    expect(err.code).toBe("INVALID_CREDENTIALS");
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });
});
