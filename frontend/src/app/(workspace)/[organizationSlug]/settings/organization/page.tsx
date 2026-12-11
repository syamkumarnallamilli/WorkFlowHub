"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { SettingsTabs } from "@/components/layout/SettingsTabs";
import { ErrorState } from "@/components/data-display/ErrorState";
import { FormAlert } from "@/components/forms/FormAlert";
import { TextField } from "@/components/forms/TextField";
import { usePermissions } from "@/features/auth/usePermissions";
import { organizationApi, type OrganizationResponse } from "@/features/organizations/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";

function OrganizationForm({ organization, editable }: { organization: OrganizationResponse; editable: boolean }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState(organization.name);

  const save = useMutation({
    mutationFn: () => organizationApi.update(organization.id, { name: name.trim() }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["organization"] }),
  });

  const fieldErrors = save.error instanceof ApiError ? save.error.fieldErrors : {};

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (editable && name.trim() && !save.isPending) save.mutate();
  }

  return (
    <form onSubmit={submit} className="space-y-4" noValidate>
      {save.isError && Object.keys(fieldErrors).length === 0 && <FormAlert>{getErrorMessage(save.error)}</FormAlert>}
      {save.isSuccess && <FormAlert tone="success">Organization updated.</FormAlert>}

      <TextField label="Name" maxLength={100} value={name} disabled={!editable}
        onChange={(e) => setName(e.target.value)} error={fieldErrors.name} />
      <TextField label="URL name (slug)" value={organization.slug} disabled
        hint="The slug is part of every workspace address and cannot be changed here." readOnly />
      <TextField label="Primary location"
        value={[organization.primaryLocationName, organization.city, organization.country].filter(Boolean).join(", ")}
        disabled readOnly />

      {editable ? (
        <div className="flex justify-end">
          <Button type="submit" disabled={save.isPending || !name.trim() || name.trim() === organization.name}>
            {save.isPending ? "Saving…" : "Save changes"}
          </Button>
        </div>
      ) : (
        <p className="text-xs text-[var(--muted)]">Only organization administrators can change these settings.</p>
      )}
    </form>
  );
}

export default function OrganizationSettingsPage() {
  const { organizationId, isAdmin } = usePermissions();

  const organization = useQuery({
    queryKey: ["organization", organizationId],
    queryFn: ({ signal }) => organizationApi.get(organizationId as number, signal),
    enabled: organizationId !== null,
  });

  return (
    <PageContainer>
      <PageHeader eyebrow="Settings" title="Organization" description="Details of this workspace." />
      <SettingsTabs />

      <Surface className="p-4 sm:p-6">
        {organization.isPending && <Skeleton className="h-40 w-full" />}
        {organization.isError && (
          <ErrorState
            title="Could not load the organization"
            description={getErrorMessage(organization.error)}
            action={<Button variant="secondary" size="sm" onClick={() => organization.refetch()}>Try again</Button>}
          />
        )}
        {organization.isSuccess && (
          <OrganizationForm key={organization.dataUpdatedAt} organization={organization.data} editable={isAdmin} />
        )}
      </Surface>
    </PageContainer>
  );
}
