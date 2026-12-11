import { apiClient } from "@/lib/api/Client";
import type { PagedResponse } from "@/features/tasks/api";

export type NotificationType =
  | "TASK_ASSIGNED"
  | "TASK_UPDATED"
  | "TASK_DUE"
  | "TASK_COMMENTED"
  | "PROJECT_ADDED"
  | "PROJECT_UPDATED"
  | "PROJECT_MEMBER_ADDED"
  | "ROLE_CHANGED";

/** Mirrors backend NotificationResponse. */
export interface AppNotification {
  id: number;
  type: NotificationType;
  title: string;
  message: string;
  read: boolean;
  createdAt: string;
}

export const notificationApi = {
  list: (
    params: { page: number; size: number; unreadOnly: boolean },
    signal?: AbortSignal,
  ) =>
    apiClient<PagedResponse<AppNotification>>("/api/notifications", {
      query: params,
      signal,
    }),

  unreadCount: (signal?: AbortSignal) =>
    apiClient<{ count: number }>("/api/notifications/unread-count", { signal }),

  markRead: (id: number) =>
    apiClient<void>(`/api/notifications/${id}/read`, { method: "PATCH" }),

  markAllRead: () =>
    apiClient<{ updated: number }>("/api/notifications/read-all", {
      method: "POST",
    }),
};
