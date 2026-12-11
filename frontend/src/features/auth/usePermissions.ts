"use client";

import { useSession } from "./useSession";

export type OrgRole = "ORG_ADMIN" | "MANAGER" | "MEMBER";

/**
 * UI-only hints derived from the active organization role.
 * The backend remains the authority and re-checks every request.
 */
export function usePermissions() {
  const { organizations, activeOrganizationId, user } = useSession();

  const role: OrgRole | null =
    organizations.find((o) => o.organizationId === activeOrganizationId)
      ?.role ?? null;

  return {
    role,
    userId: user?.id ?? null,
    organizationId: activeOrganizationId,
    isAdmin: role === "ORG_ADMIN",
    canManage: role === "ORG_ADMIN" || role === "MANAGER",
  };
}
