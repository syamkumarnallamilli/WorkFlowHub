import { apiClient } from "@/lib/api/Client";
import type { ProjectStatus } from "./types";

/** Mirrors backend ProjectResponse. */
export interface ProjectDto {
  id: number;
  organizationId: number;
  name: string;
  description: string | null;
  status: ProjectStatus;
  createdBy: number;
  startDate: string | null;
  dueDate: string | null;
  createdAt: string;
  updatedAt: string;
}

/** Mirrors backend CreateProjectRequest. */
export interface CreateProjectInput {
  name: string;
  description?: string;
  startDate?: string;
  dueDate?: string;
}

export const projectApi = {
  list: (signal?: AbortSignal) =>
    apiClient<ProjectDto[]>("/api/projects", { signal }),

  get: (projectId: number, signal?: AbortSignal) =>
    apiClient<ProjectDto>(`/api/projects/${projectId}`, { signal }),

  create: (body: CreateProjectInput) =>
    apiClient<ProjectDto>("/api/projects", { method: "POST", body }),
};

/** Mirrors backend ProjectMemberResponse. */
export interface ProjectMember {
  projectMemberId: number;
  projectId: number;
  userId: number;
  username: string;
  firstName: string;
  lastName: string | null;
  email: string;
  joinedAt: string;
}

/** Mirrors backend ProjectTeamResponse. */
export interface ProjectTeam {
  projectTeamId: number;
  projectId: number;
  teamId: number;
  teamName: string;
  teamKey: string;
  joinedAt: string;
}

/**
 * Teams and members are separate relationships: adding a team to a project
 * never adds its people. Members are added explicitly, one by one.
 */
export const projectRelationsApi = {
  members: (projectId: number, signal?: AbortSignal) =>
    apiClient<ProjectMember[]>(`/api/projects/${projectId}/members`, { signal }),

  addMember: (projectId: number, userId: number) =>
    apiClient<ProjectMember>(`/api/projects/${projectId}/members`, {
      method: "POST",
      body: { userId },
    }),

  removeMember: (projectId: number, userId: number) =>
    apiClient<void>(`/api/projects/${projectId}/members/${userId}`, {
      method: "DELETE",
    }),

  teams: (projectId: number, signal?: AbortSignal) =>
    apiClient<ProjectTeam[]>(`/api/projects/${projectId}/teams`, { signal }),

  addTeam: (projectId: number, teamId: number) =>
    apiClient<ProjectTeam>(`/api/projects/${projectId}/teams`, {
      method: "POST",
      body: { teamId },
    }),

  removeTeam: (projectId: number, teamId: number) =>
    apiClient<void>(`/api/projects/${projectId}/teams/${teamId}`, {
      method: "DELETE",
    }),
};
