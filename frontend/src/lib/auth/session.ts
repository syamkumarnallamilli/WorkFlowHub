/**
 * In-memory session store.
 *
 * - The access token is kept ONLY in memory (never localStorage), so an XSS
 *   payload cannot read it from storage. The refresh token lives in an
 *   HttpOnly cookie managed by the backend.
 * - The active organization id is remembered in sessionStorage purely for UX:
 *   after a page reload or token refresh the backend issues a user-level token,
 *   so the client must re-select the organization. It is not a credential and
 *   the backend re-validates membership on every selection.
 */
import type { SessionUser, OrganizationContext } from "@/features/auth/types";

export interface SessionState {
  status: "unknown" | "authenticated" | "anonymous";
  accessToken: string | null;
  user: SessionUser | null;
  organizations: OrganizationContext[];
  activeOrganizationId: number | null;
}

const ACTIVE_ORG_KEY = "wfh.activeOrganizationId";

let state: SessionState = {
  status: "unknown",
  accessToken: null,
  user: null,
  organizations: [],
  activeOrganizationId: null,
};

const listeners = new Set<() => void>();

function emit() {
  listeners.forEach((listener) => listener());
}

function readStoredOrganizationId(): number | null {
  if (typeof window === "undefined") return null;
  try {
    const raw = window.sessionStorage.getItem(ACTIVE_ORG_KEY);
    const parsed = raw ? Number(raw) : NaN;
    return Number.isFinite(parsed) ? parsed : null;
  } catch {
    return null;
  }
}

function storeOrganizationId(id: number | null) {
  if (typeof window === "undefined") return;
  try {
    if (id === null) window.sessionStorage.removeItem(ACTIVE_ORG_KEY);
    else window.sessionStorage.setItem(ACTIVE_ORG_KEY, String(id));
  } catch {
    /* storage unavailable (private mode) - non-fatal */
  }
}

export const session = {
  getState: (): SessionState => state,

  subscribe(listener: () => void) {
    listeners.add(listener);
    return () => listeners.delete(listener);
  },

  /** Server snapshot for useSyncExternalStore (the server never has a session). */
  getServerState: (): SessionState => ANONYMOUS_SERVER_STATE,

  getAccessToken: () => state.accessToken,

  getRememberedOrganizationId: () =>
    state.activeOrganizationId ?? readStoredOrganizationId(),

  /** Store the result of login / refresh / select-organization. */
  setAuthenticated(input: {
    accessToken: string;
    user: SessionUser;
    organizations: OrganizationContext[];
    activeOrganizationId?: number | null;
  }) {
    const activeOrganizationId =
      input.activeOrganizationId !== undefined
        ? input.activeOrganizationId
        : state.activeOrganizationId;

    state = {
      status: "authenticated",
      accessToken: input.accessToken,
      user: input.user,
      organizations: input.organizations,
      activeOrganizationId,
    };
    storeOrganizationId(activeOrganizationId);
    emit();
  },

  setActiveOrganization(id: number | null) {
    state = { ...state, activeOrganizationId: id };
    storeOrganizationId(id);
    emit();
  },

  clear() {
    state = {
      status: "anonymous",
      accessToken: null,
      user: null,
      organizations: [],
      activeOrganizationId: null,
    };
    storeOrganizationId(null);
    emit();
  },

  markAnonymous() {
    if (state.status !== "anonymous") {
      state = { ...state, status: "anonymous" };
      emit();
    }
  },
};

const ANONYMOUS_SERVER_STATE: SessionState = {
  status: "unknown",
  accessToken: null,
  user: null,
  organizations: [],
  activeOrganizationId: null,
};
