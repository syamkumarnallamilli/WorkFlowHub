/** Mirrors backend auth DTOs: AuthResponse, UserResponse, OrganizationContextResponse. */
export interface SessionUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string | null;
  username: string;
  emailVerified: boolean;
  platformRole: string;
}

export interface OrganizationContext {
  organizationId: number;
  organizationName: string;
  organizationSlug: string;
  role: "ORG_ADMIN" | "MANAGER" | "MEMBER";
}

export interface AuthResponse {
  /** May be null/absent for register (account not verified yet). */
  accessToken: string | null;
  user: SessionUser;
  organizations: OrganizationContext[] | null;
}

export interface RegisterRequest {
  email: string;
  username: string;
  password: string;
  firstName: string;
  lastName?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface VerifyEmailRequest {
  email: string;
  otp: string;
}

export interface ResendVerificationRequest {
  email: string;
}
