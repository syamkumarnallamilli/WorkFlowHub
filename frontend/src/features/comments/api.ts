import { apiClient } from "@/lib/api/Client";
import type { PagedResponse } from "@/features/tasks/api";

/** Mirrors backend CommentResponse. */
export interface TaskComment {
  id: number;
  taskId: number;
  userId: number;
  authorName: string;
  content: string;
  createdAt: string;
  updatedAt: string;
}

const base = (projectId: number, taskId: number) =>
  `/api/projects/${projectId}/tasks/${taskId}/comments`;

export const commentApi = {
  list: (projectId: number, taskId: number, page: number, signal?: AbortSignal) =>
    apiClient<PagedResponse<TaskComment>>(base(projectId, taskId), {
      query: { page, size: 50 },
      signal,
    }),

  add: (projectId: number, taskId: number, content: string) =>
    apiClient<TaskComment>(base(projectId, taskId), { method: "POST", body: { content } }),

  update: (projectId: number, taskId: number, commentId: number, content: string) =>
    apiClient<TaskComment>(`${base(projectId, taskId)}/${commentId}`, {
      method: "PUT",
      body: { content },
    }),

  remove: (projectId: number, taskId: number, commentId: number) =>
    apiClient<void>(`${base(projectId, taskId)}/${commentId}`, { method: "DELETE" }),
};
