import { apiClient } from "@/lib/api/Client";

export type TaskStatus =
  | "TODO"
  | "IN_PROGRESS"
  | "IN_REVIEW"
  | "DONE"
  | "CANCELLED";

export type TaskPriority = "LOW" | "MEDIUM" | "HIGH" | "URGENT";

/** Mirrors backend TaskResponse. */
export interface TaskDto {
  id: number;
  projectId: number;
  organizationId: number;
  createdBy: number;
  assignedToUserId: number | null;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate: string | null;
  version: number;
  createdAt: string;
  updatedAt: string;
}

/** Mirrors backend PagedResponse. page is zero-based. */
export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CreateTaskInput {
  title: string;
  description?: string;
  dueDate?: string;
}

export const STATUS_LABELS: Record<TaskStatus, string> = {
  TODO: "To do",
  IN_PROGRESS: "In progress",
  IN_REVIEW: "In review",
  DONE: "Done",
  CANCELLED: "Cancelled",
};

/**
 * Mirrors the transition table enforced by the backend (TaskServiceImpl).
 * The backend is authoritative; this only decides which options to offer.
 */
const TRANSITIONS: Record<TaskStatus, TaskStatus[]> = {
  TODO: ["IN_PROGRESS", "CANCELLED"],
  IN_PROGRESS: ["TODO", "IN_REVIEW", "DONE", "CANCELLED"],
  IN_REVIEW: ["IN_PROGRESS", "DONE", "CANCELLED"],
  DONE: ["IN_PROGRESS"],
  CANCELLED: ["TODO"],
};

/** Statuses a person may move a task to. Assignees cannot cancel or reopen. */
export function allowedNextStatuses(
  current: TaskStatus,
  privileged: boolean,
): TaskStatus[] {
  return TRANSITIONS[current].filter((target) => {
    const restricted =
      target === "CANCELLED" || current === "DONE" || current === "CANCELLED";
    return privileged || !restricted;
  });
}

export const taskApi = {
  listPage: (
    projectId: number,
    params: { page: number; size: number },
    signal?: AbortSignal,
  ) =>
    apiClient<PagedResponse<TaskDto>>(`/api/projects/${projectId}/tasks/page`, {
      query: params,
      signal,
    }),

  get: (projectId: number, taskId: number, signal?: AbortSignal) =>
    apiClient<TaskDto>(`/api/projects/${projectId}/tasks/${taskId}`, { signal }),

  /** Tasks assigned to the current user across projects. */
  mine: (params: { page: number; size: number }, signal?: AbortSignal) =>
    apiClient<PagedResponse<TaskDto>>("/api/tasks/mine", { query: params, signal }),

  create: (projectId: number, body: CreateTaskInput) =>
    apiClient<TaskDto>(`/api/projects/${projectId}/tasks`, {
      method: "POST",
      body,
    }),

  /** The backend requires the assignee to be an active org member AND an explicit project member. */
  assign: (task: TaskDto, userId: number) =>
    apiClient<TaskDto>(
      `/api/projects/${task.projectId}/tasks/${task.id}/assignee`,
      { method: "PATCH", body: { userId } },
    ),

  /** Sends the task version so a stale edit is rejected with 409. */
  changeStatus: (task: TaskDto, status: TaskStatus) =>
    apiClient<TaskDto>(`/api/projects/${task.projectId}/tasks/${task.id}`, {
      method: "PATCH",
      body: { status, version: task.version },
    }),
};
