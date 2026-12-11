import { apiClient } from "@/lib/api/Client";

/** Mirrors backend InvitationPreviewResponse. */
export interface InvitationPreview {
  organizationName: string;
  email: string;
  role: "ORG_ADMIN" | "MANAGER" | "MEMBER";
  expired: boolean;
}

export const invitationApi = {
  /** Public: the token itself is the credential and does not authenticate the caller. */
  preview: (token: string, signal?: AbortSignal) =>
    apiClient<InvitationPreview>(`/api/invitations/${encodeURIComponent(token)}`, {
      auth: false,
      signal,
    }),

  accept: (token: string) =>
    apiClient<void>(`/api/invitations/${encodeURIComponent(token)}/accept`, {
      method: "POST",
    }),

  reject: (token: string) =>
    apiClient<void>(`/api/invitations/${encodeURIComponent(token)}/reject`, {
      method: "POST",
    }),
};
