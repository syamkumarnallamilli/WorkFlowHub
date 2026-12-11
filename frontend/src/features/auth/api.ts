import { apiClient } from "@/lib/api/Client";
import { session } from "@/lib/auth/session";
import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  ResendVerificationRequest,
  SessionUser,
  VerifyEmailRequest,
} from "./types";

export const authApi = {
  register: (body: RegisterRequest) =>
    apiClient<AuthResponse>("/api/auth/register", {
      method: "POST",
      body,
      auth: false,
    }),

  verifyEmail: (body: VerifyEmailRequest) =>
    apiClient<SessionUser>("/api/auth/verify-email", {
      method: "POST",
      body,
      auth: false,
    }),

  resendVerification: (body: ResendVerificationRequest) =>
    apiClient<void>("/api/auth/resend-verification", {
      method: "POST",
      body,
      auth: false,
    }),

  async login(body: LoginRequest): Promise<AuthResponse> {
    const response = await apiClient<AuthResponse>("/api/auth/login", {
      method: "POST",
      body,
      auth: false,
    });

    if (response.accessToken) {
      session.setAuthenticated({
        accessToken: response.accessToken,
        user: response.user,
        organizations: response.organizations ?? [],
        activeOrganizationId: null,
      });
    }
    return response;
  },

  /** Always succeeds (204): the API never reveals whether an email has an account. */
  forgotPassword: (email: string) =>
    apiClient<void>("/api/auth/forgot-password", {
      method: "POST",
      body: { email },
      auth: false,
    }),

  resetPassword: (body: { email: string; otp: string; newPassword: string }) =>
    apiClient<void>("/api/auth/reset-password", {
      method: "POST",
      body,
      auth: false,
    }),

  /** Establish tenant context. The returned token carries the organization. */
  async selectOrganization(organizationId: number): Promise<AuthResponse> {
    const response = await apiClient<AuthResponse>(
      `/api/auth/organizations/${organizationId}/select`,
      { method: "POST" },
    );

    if (response.accessToken) {
      session.setAuthenticated({
        accessToken: response.accessToken,
        user: response.user,
        organizations: response.organizations ?? session.getState().organizations,
        activeOrganizationId: organizationId,
      });
    }
    return response;
  },

  async logout(): Promise<void> {
    try {
      await apiClient<void>("/api/auth/logout", {
        method: "POST",
        auth: false,
      });
    } finally {
      // Always drop local state, even if the network call failed.
      session.clear();
    }
  },

  me: () => apiClient<SessionUser>("/api/auth/me"),
};
