"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { TextField } from "@/components/forms/TextField";
import { Button } from "@/components/ui/Button";
import { authApi } from "@/features/auth/api";
import { useRequireSession } from "@/features/auth/useSession";
import {
  organizationApi,
  type CreateOrganizationRequest,
} from "@/features/organizations/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import type { FieldErrors } from "@/lib/api/types";

const EMPTY: CreateOrganizationRequest = {
  name: "",
  slug: "",
  locationName: "",
  addressLine1: "",
  city: "",
  state: "",
  country: "",
  postalCode: "",
};

function toSlug(value: string) {
  return value
    .toLowerCase()
    .trim()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 100);
}

export default function CreateOrganizationPage() {
  const router = useRouter();
  const sessionState = useRequireSession();

  const [form, setForm] = useState(EMPTY);
  const [slugEdited, setSlugEdited] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = (key: keyof CreateOrganizationRequest, value: string) =>
    setForm((current) => ({ ...current, [key]: value }));

  function handleNameChange(value: string) {
    setForm((current) => ({
      ...current,
      name: value,
      slug: slugEdited ? current.slug : toSlug(value),
    }));
  }

  const complete = Object.values(form).every((value) => value.trim() !== "");

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy || !complete) return;

    setBusy(true);
    setError(null);
    setFieldErrors({});

    try {
      const organization = await organizationApi.create({
        ...form,
        name: form.name.trim(),
        slug: form.slug.trim(),
      });

      // Creating an organization does not switch context by itself:
      // select it so the new token carries the tenant.
      await authApi.selectOrganization(organization.id);
      router.replace(`/${organization.slug}/overview`);
    } catch (err) {
      if (err instanceof ApiError) {
        if (err.code === "ORGANIZATION_SLUG_ALREADY_EXISTS") {
          setFieldErrors({ slug: err.message });
        } else if (Object.keys(err.fieldErrors).length > 0) {
          setFieldErrors(err.fieldErrors);
        } else {
          setError(err.message);
        }
      } else {
        setError(getErrorMessage(err));
      }
      setBusy(false);
    }
  }

  return (
    <AuthCard
      wide
      title="Create your organization"
      description="You become its administrator. You can invite people afterwards."
      footer={
        <Link href="/organizations" className="text-[var(--primary)] hover:underline">
          Back to organizations
        </Link>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-6" noValidate>
        {error && <FormAlert>{error}</FormAlert>}

        <fieldset className="space-y-4" disabled={busy || sessionState.status !== "authenticated"}>
          <legend className="mb-1 text-sm font-semibold">Organization</legend>

          <div className="grid gap-4 sm:grid-cols-2">
            <TextField
              label="Name"
              required
              maxLength={100}
              value={form.name}
              onChange={(e) => handleNameChange(e.target.value)}
              error={fieldErrors.name}
            />
            <TextField
              label="URL name (slug)"
              required
              maxLength={100}
              hint="Appears in your workspace address."
              value={form.slug}
              onChange={(e) => {
                setSlugEdited(true);
                set("slug", toSlug(e.target.value));
              }}
              error={fieldErrors.slug}
            />
          </div>
        </fieldset>

        <fieldset className="space-y-4" disabled={busy || sessionState.status !== "authenticated"}>
          <legend className="mb-1 text-sm font-semibold">Primary location</legend>

          <div className="grid gap-4 sm:grid-cols-2">
            <TextField
              label="Location name"
              required
              maxLength={100}
              value={form.locationName}
              onChange={(e) => set("locationName", e.target.value)}
              error={fieldErrors.locationName}
            />
            <TextField
              label="Address"
              required
              maxLength={255}
              autoComplete="address-line1"
              value={form.addressLine1}
              onChange={(e) => set("addressLine1", e.target.value)}
              error={fieldErrors.addressLine1}
            />
            <TextField
              label="City"
              required
              maxLength={100}
              autoComplete="address-level2"
              value={form.city}
              onChange={(e) => set("city", e.target.value)}
              error={fieldErrors.city}
            />
            <TextField
              label="State"
              required
              maxLength={100}
              autoComplete="address-level1"
              value={form.state}
              onChange={(e) => set("state", e.target.value)}
              error={fieldErrors.state}
            />
            <TextField
              label="Country"
              required
              maxLength={100}
              autoComplete="country-name"
              value={form.country}
              onChange={(e) => set("country", e.target.value)}
              error={fieldErrors.country}
            />
            <TextField
              label="Postal code"
              required
              maxLength={20}
              autoComplete="postal-code"
              value={form.postalCode}
              onChange={(e) => set("postalCode", e.target.value)}
              error={fieldErrors.postalCode}
            />
          </div>
        </fieldset>

        <Button type="submit" size="lg" className="w-full" disabled={busy || !complete}>
          {busy ? "Creating organization…" : "Create organization"}
        </Button>
      </form>
    </AuthCard>
  );
}
