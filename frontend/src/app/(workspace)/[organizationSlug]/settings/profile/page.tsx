"use client";

import { useQuery } from "@tanstack/react-query";

import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { SettingsTabs } from "@/components/layout/SettingsTabs";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { employeeApi } from "@/features/employees/api";
import { ProfileForm } from "@/features/employees/ProfileForm";
import { getErrorMessage } from "@/lib/api/error";

export default function MyProfilePage() {
  const { organizationId } = usePermissions();

  const profile = useQuery({
    queryKey: ["employee", "me", organizationId],
    queryFn: ({ signal }) => employeeApi.me(signal),
    enabled: organizationId !== null,
  });

  return (
    <PageContainer>
      <PageHeader eyebrow="Settings" title="My profile" description="Your professional profile in this organization." />
      <SettingsTabs />

      <Surface className="p-4 sm:p-6">
        {profile.isPending && <Skeleton className="h-40 w-full" />}
        {profile.isError && (
          <ErrorState
            title="Could not load your profile"
            description={getErrorMessage(profile.error)}
            action={<Button variant="secondary" size="sm" onClick={() => profile.refetch()}>Try again</Button>}
          />
        )}
        {profile.isSuccess && (
          <ProfileForm
            key={profile.dataUpdatedAt}
            profile={profile.data}
            save={employeeApi.updateMe}
            queryKeyToRefresh={["employee"]}
          />
        )}
      </Surface>
    </PageContainer>
  );
}
