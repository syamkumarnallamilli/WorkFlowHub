"use client";

import Link from "next/link";
import { useParams } from "next/navigation";

import {
  DataTable,
  type ColumnDef,
} from "@/components/data-display/DataTable";
import type { ProjectDto } from "../api";
import { ProjectStatusBadge } from "./ProjectStatusBadge";

interface ProjectTableProps {
  projects: ProjectDto[];
}

const formatDate = (value: string | null) =>
  value ? new Date(value).toLocaleDateString() : "—";

export function ProjectTable({ projects }: ProjectTableProps) {
  const { organizationSlug } = useParams<{ organizationSlug: string }>();

  const columns: ColumnDef<ProjectDto>[] = [
    {
      id: "project",
      header: "Project",
      accessorKey: "name",
      sortable: true,
      className: "min-w-[260px]",
      cell: (project) => (
        <div className="min-w-0">
          <Link
            href={`/${organizationSlug}/projects/${project.id}`}
            className="block truncate font-medium text-white transition-colors hover:text-primary"
          >
            {project.name}
          </Link>
          {project.description && (
            <div className="truncate text-sm text-white/50">
              {project.description}
            </div>
          )}
        </div>
      ),
    },
    {
      id: "status",
      header: "Status",
      accessorKey: "status",
      sortable: true,
      cell: (project) => <ProjectStatusBadge status={project.status} />,
    },
    {
      id: "start",
      header: "Start",
      accessor: (project) => project.startDate ?? "",
      sortable: true,
      cell: (project) => (
        <span className="whitespace-nowrap text-xs text-[var(--muted)]">
          {formatDate(project.startDate)}
        </span>
      ),
    },
    {
      id: "due",
      header: "Due",
      accessor: (project) => project.dueDate ?? "",
      sortable: true,
      cell: (project) => (
        <span className="whitespace-nowrap text-xs text-[var(--muted)]">
          {formatDate(project.dueDate)}
        </span>
      ),
    },
    {
      id: "updated",
      header: "Updated",
      accessor: (project) => project.updatedAt,
      sortable: true,
      cell: (project) => (
        <span className="whitespace-nowrap text-xs text-[var(--muted)]">
          {formatDate(project.updatedAt)}
        </span>
      ),
    },
  ];

  return (
    <>
      {/* Small screens: cards instead of a wide table. */}
      <ul className="divide-y divide-white/[0.06] md:hidden">
        {projects.map((project) => (
          <li key={project.id} className="min-w-0 px-4 py-4">
            <div className="flex items-start justify-between gap-3">
              <Link
                href={`/${organizationSlug}/projects/${project.id}`}
                className="min-w-0 font-medium text-white [overflow-wrap:anywhere] hover:text-primary"
              >
                {project.name}
              </Link>
              <ProjectStatusBadge status={project.status} />
            </div>
            {project.description && (
              <p className="mt-1 line-clamp-2 text-sm text-white/50">
                {project.description}
              </p>
            )}
            <p className="mt-2 text-xs text-[var(--muted)]">
              Due {formatDate(project.dueDate)}
            </p>
          </li>
        ))}
      </ul>

      <div className="hidden md:block">
        <DataTable
          data={projects}
          columns={columns}
          getRowId={(project) => String(project.id)}
        />
      </div>
    </>
  );
}
