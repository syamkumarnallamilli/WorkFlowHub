import { apiClient } from "@/lib/api/Client";

/** Mirrors backend CreateOrganizationRequest. */
export interface CreateOrganizationRequest {
  name: string;
  slug: string;
  locationName: string;
  addressLine1: string;
  city: string;
  state: string;
  country: string;
  postalCode: string;
}

/** Mirrors backend OrganizationResponse. */
export interface OrganizationResponse {
  id: number;
  name: string;
  slug: string;
  status: string;
  primaryLocationId: number | null;
  primaryLocationName: string | null;
  city: string | null;
  state: string | null;
  country: string | null;
  postalCode: string | null;
  role: string | null;
}

export const organizationApi = {
  create: (body: CreateOrganizationRequest) =>
    apiClient<OrganizationResponse>("/api/organizations", {
      method: "POST",
      body,
    }),

  list: (signal?: AbortSignal) =>
    apiClient<OrganizationResponse[]>("/api/organizations", { signal }),

  /** Organization admins only. Omitted fields stay unchanged. */
  update: (organizationId: number, body: { name?: string }) =>
    apiClient<OrganizationResponse>(`/api/organizations/${organizationId}`, {
      method: "PUT",
      body,
    }),

  get: (organizationId: number, signal?: AbortSignal) =>
    apiClient<OrganizationResponse>(`/api/organizations/${organizationId}`, {
      signal,
    }),
};
