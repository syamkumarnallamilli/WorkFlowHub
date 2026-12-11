"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft } from "lucide-react";

import { Avatar } from "@/components/ui/Avatar";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { employeeApi } from "@/features/employees/api";
import { ProfileForm } from "@/features/employees/ProfileForm";
import { fullName } from "@/features/members/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";

const ROLE_LABELS = { ORG_ADMIN: "Administrator", MANAGER: "Manager", MEMBER: "Member" } as const;

export default function EmployeeProfilePage() {
  const { organizationSlug, userId: userIdParam } = useParams<{ organizationSlug: string; userId: string }>();
  const userId = Number(userIdParam);
  const { organizationId, isAdmin } = usePermissions();

  const profile = useQuery({
    queryKey: ["employee", organizationId, userId],
    queryFn: ({ signal }) => employeeApi.get(userId, signal),
    enabled: Number.isFinite(userId) && organizationId !== null,
    retry: (count, error) => !(error instanceof ApiError && [403, 404].includes(error.status)) && count < 2,
  });

  const back = (
    <Link href={`/${organizationSlug}/members`} className="mb-4 inline-flex items-center gap-1.5 text-xs text-[var(--muted)] hover:text-white">
      <ArrowLeft size={14} />
      All members
    </Link>
  );

  if (profile.isPending) {
    return <PageContainer>{back}<Skeleton className="h-48 w-full" /></PageContainer>;
  }

  if (profile.isError) {
    const notFound = profile.error instanceof ApiError && [403, 404].includes(profile.error.status);
    return (
      <PageContainer>
        {back}
        <ErrorState
          title={notFound ? "Person not found" : "Could not load this profile"}
          description={notFound ? "They may not belong to this organization." : getErrorMessage(profile.error)}
          action={notFound ? undefined : <Button variant="secondary" size="sm" onClick={() => profile.refetch()}>Try again</Button>}
        />
      </PageContainer>
    );
  }

  const data = profile.data;

  return (
    <PageContainer>
      {back}
      <PageHeader eyebrow={ROLE_LABELS[data.organizationRole]} title={fullName(data)} description={data.email} />

      <Surface className="p-4 sm:p-6">
        <div className="mb-6 flex items-center gap-3">
          <Avatar name={fullName(data)} size="lg" />
          <div>
            <p className="text-sm font-medium">{data.designation ?? "No designation yet"}</p>
            <p className="text-xs text-[var(--muted-foreground)]">{data.department ?? "No department"}</p>
          </div>
        </div>

        {isAdmin ? (
          <ProfileForm
            key={profile.dataUpdatedAt}
            profile={data}
            save={(body) => employeeApi.update(userId, body)}
            queryKeyToRefresh={["employee"]}
          />
        ) : (
          <dl className="grid gap-4 text-sm sm:grid-cols-2">
            <div><dt className="text-xs text-[var(--muted)]">Experience</dt><dd>{data.totalExperienceMonths !== null ? `${data.totalExperienceMonths} months` : "—"}</dd></div>
            <div><dt className="text-xs text-[var(--muted)]">Started</dt><dd>{data.employmentStartDate ? new Date(data.employmentStartDate).toLocaleDateString() : "—"}</dd></div>
            <div className="sm:col-span-2">
              <dt className="mb-1 text-xs text-[var(--muted)]">Skills</dt>
              <dd className="flex flex-wrap gap-2">
                {data.skills.length === 0 ? "—" : data.skills.map((skill) => <Badge key={skill}>{skill}</Badge>)}
              </dd>
            </div>
          </dl>
        )}
      </Surface>
    </PageContainer>
  );
}
