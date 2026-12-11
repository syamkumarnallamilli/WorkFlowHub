"use client";

import { Plus, FolderKanban } from "lucide-react";
import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { useParams, useRouter } from "next/navigation";

import { Button } from "@/components/ui/Button";
import { Surface } from "@/components/ui/Surface";
import { Skeleton } from "@/components/ui/Skeleton";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { FilterBar } from "@/components/data-display/FilterBar";
import { ProjectTable } from "@/features/projects/components/ProjectTable";
import { CreateProjectDialog } from "@/features/projects/components/CreateProjectDialog";
import { projectApi } from "@/features/projects/api";
import type { ProjectStatus } from "@/features/projects/types";
import { useSession } from "@/features/auth/useSession";
import { getErrorMessage } from "@/lib/api/error";

export default function ProjectsPage() {
  const router = useRouter();
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const { organizations, activeOrganizationId } = useSession();

  const [search, setSearch] = useState("");
  const [status, setStatus] = useState<ProjectStatus | "ALL">("ALL");
  const [createOpen, setCreateOpen] = useState(false);

  const role = organizations.find(
    (o) => o.organizationId === activeOrganizationId,
  )?.role;
  const canCreate = role === "ORG_ADMIN" || role === "MANAGER";

  const projects = useQuery({
    queryKey: ["projects", activeOrganizationId],
    queryFn: ({ signal }) => projectApi.list(signal),
    enabled: activeOrganizationId !== null,
  });

  const filtered = useMemo(() => {
    const query = search.trim().toLowerCase();
    return (projects.data ?? []).filter(
      (project) =>
        (!query ||
          project.name.toLowerCase().includes(query) ||
          (project.description ?? "").toLowerCase().includes(query)) &&
        (status === "ALL" || project.status === status),
    );
  }, [projects.data, search, status]);

  const clearFilters = () => {
    setSearch("");
    setStatus("ALL");
  };

  const filtersActive = Boolean(search) || status !== "ALL";

  const newProjectButton = canCreate ? (
    <Button size="md" onClick={() => setCreateOpen(true)}>
      <Plus size={16} />
      New project
    </Button>
  ) : null;

  return (
    <PageContainer>
      <PageHeader
        eyebrow="Workspace"
        title="Projects"
        description="Plan, organize and track work across your organization."
        actions={newProjectButton}
      />

      <Surface className="overflow-hidden">
        <div className="border-b border-white/[0.06] p-4 sm:p-5">
          <FilterBar
            values={{ search, status }}
            searchPlaceholder="Search projects..."
            onSearchChange={setSearch}
            onFilterChange={(filterId, value) => {
              if (filterId === "status") setStatus(value as ProjectStatus | "ALL");
            }}
            selectFilters={[
              {
                id: "status",
                placeholder: "All statuses",
                options: [
                  { label: "Active", value: "ACTIVE" },
                  { label: "Planning", value: "PLANNING" },
                  { label: "Completed", value: "COMPLETED" },
                  { label: "Archived", value: "ARCHIVED" },
                ],
              },
            ]}
            onClear={clearFilters}
          />
        </div>

        {projects.isPending && (
          <div className="space-y-3 p-5" aria-busy="true" aria-label="Loading projects">
            <Skeleton className="h-12 w-full" />
            <Skeleton className="h-12 w-full" />
            <Skeleton className="h-12 w-full" />
          </div>
        )}

        {projects.isError && (
          <ErrorState
            title="Could not load projects"
            description={getErrorMessage(projects.error)}
            action={
              <Button variant="secondary" size="sm" onClick={() => projects.refetch()}>
                Try again
              </Button>
            }
          />
        )}

        {projects.isSuccess && filtered.length > 0 && (
          <ProjectTable projects={filtered} />
        )}

        {projects.isSuccess && filtered.length === 0 && (
          <EmptyState
            icon={<FolderKanban size={20} />}
            title="No projects found"
            description={
              filtersActive
                ? "Try changing your search or filters."
                : canCreate
                  ? "Create your first project to start organizing work."
                  : "You are not a member of any project yet."
            }
            action={
              filtersActive ? (
                <Button variant="secondary" size="sm" onClick={clearFilters}>
                  Clear filters
                </Button>
              ) : canCreate ? (
                <Button size="sm" onClick={() => setCreateOpen(true)}>
                  <Plus size={14} />
                  Create project
                </Button>
              ) : undefined
            }
          />
        )}
      </Surface>

      <CreateProjectDialog
        open={createOpen}
        onClose={() => setCreateOpen(false)}
        onCreated={(project) =>
          router.push(`/${organizationSlug}/projects/${project.id}`)
        }
      />
    </PageContainer>
  );
}
