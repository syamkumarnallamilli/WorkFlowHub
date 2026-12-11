import { apiClient } from "@/lib/api/Client";

/** Mirrors backend TeamResponse. */
export interface Team {
  id: number;
  organizationId: number;
  createdBy: number;
  name: string;
  key: string;
  description: string | null;
  status: "ACTIVE" | "INACTIVE";
  createdAt: string;
  updatedAt: string;
}

/** Mirrors backend TeamMemberResponse. */
export interface TeamMember {
  teamMemberId: number;
  teamId: number;
  userId: number;
  firstName: string;
  lastName: string | null;
  email: string;
  status: string;
  joinedAt: string;
}

export const teamApi = {
  list: (signal?: AbortSignal) => apiClient<Team[]>("/api/teams", { signal }),

  get: (teamId: number, signal?: AbortSignal) =>
    apiClient<Team>(`/api/teams/${teamId}`, { signal }),

  create: (body: { name: string; key: string; description?: string }) =>
    apiClient<Team>("/api/teams", { method: "POST", body }),

  setActive: (teamId: number, active: boolean) =>
    apiClient<Team>(
      `/api/teams/${teamId}/${active ? "activate" : "deactivate"}`,
      { method: "PATCH" },
    ),

  members: (teamId: number, signal?: AbortSignal) =>
    apiClient<TeamMember[]>(`/api/teams/${teamId}/members`, { signal }),

  addMember: (teamId: number, userId: number) =>
    apiClient<TeamMember>(`/api/teams/${teamId}/members`, {
      method: "POST",
      body: { userId },
    }),

  removeMember: (teamId: number, userId: number) =>
    apiClient<void>(`/api/teams/${teamId}/members/${userId}`, {
      method: "DELETE",
    }),
};
