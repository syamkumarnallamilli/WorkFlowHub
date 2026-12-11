"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";

import { StatCard } from "@/components/data-display/StatCard";
import { ErrorState } from "@/components/data-display/ErrorState";
import { Skeleton } from "@/components/ui/Skeleton";
import { Button } from "@/components/ui/Button";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { useSession } from "@/features/auth/useSession";
import { projectApi } from "@/features/projects/api";
import { getErrorMessage } from "@/lib/api/error";

/** Overview shows only figures the API can actually supply. */
export default function OverviewPage() {
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const { user, organizations, activeOrganizationId } = useSession();

  const organization = organizations.find(
    (o) => o.organizationId === activeOrganizationId,
  );

  const projects = useQuery({
    queryKey: ["projects", activeOrganizationId],
    queryFn: ({ signal }) => projectApi.list(signal),
    enabled: activeOrganizationId !== null,
  });

  const count = (status: string) =>
    projects.data?.filter((p) => p.status === status).length ?? 0;

  return (
    <PageContainer>
      <PageHeader
        eyebrow={organization?.organizationName ?? "Workspace"}
        title={user ? `Welcome, ${user.firstName}` : "Welcome"}
        description="Your organization at a glance."
        actions={
          <Link href={`/${organizationSlug}/projects`}>
            <Button variant="secondary">View projects</Button>
          </Link>
        }
      />

      {projects.isPending && (
        <div
          className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"
          aria-busy="true"
          aria-label="Loading overview"
        >
          {[0, 1, 2, 3].map((i) => (
            <Skeleton key={i} className="h-28 w-full" />
          ))}
        </div>
      )}

      {projects.isError && (
        <ErrorState
          title="Could not load the overview"
          description={getErrorMessage(projects.error)}
          action={
            <Button variant="secondary" size="sm" onClick={() => projects.refetch()}>
              Try again
            </Button>
          }
        />
      )}

      {projects.isSuccess && (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <StatCard label="Projects" value={projects.data.length} description="Visible to you" />
          <StatCard label="Active" value={count("ACTIVE")} description="In delivery" />
          <StatCard label="Planning" value={count("PLANNING")} description="Not started" />
          <StatCard label="Completed" value={count("COMPLETED")} description="Delivered" />
        </div>
      )}
    </PageContainer>
  );
}
