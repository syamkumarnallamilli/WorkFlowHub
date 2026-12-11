import { apiClient } from "@/lib/api/Client";

/** Mirrors backend OrganizationMemberResponse. */
export interface OrganizationMember {
  userId: number;
  firstName: string;
  lastName: string | null;
  email: string;
  role: "ORG_ADMIN" | "MANAGER" | "MEMBER";
  status: "INVITED" | "ACTIVE" | "SUSPENDED" | "REMOVED";
  joinedAt: string | null;
}

/** Mirrors backend InvitationResponse. */
export interface Invitation {
  id: number;
  organizationId: number;
  organizationName: string;
  email: string;
  role: "ORG_ADMIN" | "MANAGER" | "MEMBER";
  status: string;
  expiresAt: string;
  acceptedAt: string | null;
}

export const fullName = (m: { firstName: string; lastName: string | null }) =>
  [m.firstName, m.lastName].filter(Boolean).join(" ");

export const memberApi = {
  list: (organizationId: number, signal?: AbortSignal) =>
    apiClient<OrganizationMember[]>(
      `/api/organizations/${organizationId}/members`,
      { signal },
    ),

  invitations: (organizationId: number, signal?: AbortSignal) =>
    apiClient<Invitation[]>(`/api/organizations/${organizationId}/invitations`, {
      signal,
    }),

  invite: (
    organizationId: number,
    body: { email: string; role: Invitation["role"] },
  ) =>
    apiClient<Invitation>(`/api/organizations/${organizationId}/invitations`, {
      method: "POST",
      body,
    }),

  changeRole: (organizationId: number, userId: number, role: OrganizationMember["role"]) =>
    apiClient<OrganizationMember>(
      `/api/organizations/${organizationId}/members/${userId}/role`,
      { method: "PATCH", body: { role } },
    ),

  /** The backend refuses to remove the last administrator. */
  remove: (organizationId: number, userId: number) =>
    apiClient<void>(`/api/organizations/${organizationId}/members/${userId}`, {
      method: "DELETE",
    }),

  revokeInvitation: (organizationId: number, invitationId: number) =>
    apiClient<void>(
      `/api/organizations/${organizationId}/invitations/${invitationId}`,
      { method: "DELETE" },
    ),
};
