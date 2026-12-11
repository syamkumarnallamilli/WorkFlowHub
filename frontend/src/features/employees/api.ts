import { apiClient } from "@/lib/api/Client";

/** Mirrors backend EmployeeProfileResponse. */
export interface EmployeeProfile {
  profileId: number | null;
  organizationMemberId: number;
  userId: number;
  firstName: string;
  lastName: string | null;
  username: string;
  email: string;
  organizationRole: "ORG_ADMIN" | "MANAGER" | "MEMBER";
  designation: string | null;
  department: string | null;
  totalExperienceMonths: number | null;
  employmentStartDate: string | null;
  skills: string[];
}

/** Mirrors backend UpdateEmployeeProfileRequest. Omitted fields stay unchanged. */
export interface UpdateEmployeeProfileInput {
  designation?: string;
  department?: string;
  totalExperienceMonths?: number;
  employmentStartDate?: string;
  skills?: string[];
}

export const employeeApi = {
  me: (signal?: AbortSignal) =>
    apiClient<EmployeeProfile>("/api/employees/me/profile", { signal }),

  updateMe: (body: UpdateEmployeeProfileInput) =>
    apiClient<EmployeeProfile>("/api/employees/me/profile", { method: "PUT", body }),

  get: (userId: number, signal?: AbortSignal) =>
    apiClient<EmployeeProfile>(`/api/employees/${userId}`, { signal }),

  /** Organization admins only. */
  update: (userId: number, body: UpdateEmployeeProfileInput) =>
    apiClient<EmployeeProfile>(`/api/employees/${userId}/profile`, { method: "PUT", body }),
};

export const parseSkills = (text: string): string[] =>
  Array.from(
    new Set(
      text
        .split(",")
        .map((skill) => skill.trim())
        .filter(Boolean),
    ),
  );
