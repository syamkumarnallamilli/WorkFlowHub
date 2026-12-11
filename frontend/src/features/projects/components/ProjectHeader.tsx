"use client";

import {
  ArrowLeft,
  MoreHorizontal,
  Pencil,
  Plus,
} from "lucide-react";
import Link from "next/link";

import { Avatar } from "@/components/ui/Avatar";
import { Button } from "@/components/ui/Button";
import { ProgressBar } from "@/components/ui/ProgressBar";

import { ProjectStatusBadge } from "./ProjectStatusBadge";
import type { Project } from "../types";
import { ProjectNavigation } from "./ProjectNavigation";

interface ProjectHeaderProps {
  project: Project;
}

export function ProjectHeader({
  project,
}: ProjectHeaderProps) {
  return (
    <div className="border-b border-white/[0.06]">
      <div className="mx-auto max-w-[1600px] px-4 py-5 sm:px-6 lg:px-8">
        <Link
          href="/workflowhub/projects"
          className="mb-5 inline-flex items-center gap-2 text-xs text-[var(--muted)] transition-colors hover:text-white"
        >
          <ArrowLeft size={14} />
          Projects
        </Link>

        <div className="flex flex-col gap-5 xl:flex-row xl:items-start xl:justify-between">
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-3">
              <h1 className="text-2xl font-semibold tracking-tight text-white sm:text-3xl">
                {project.name}
              </h1>

              <ProjectStatusBadge
                status={project.status}
              />
            </div>

            <p className="mt-2 max-w-3xl text-sm leading-6 text-[var(--muted)]">
              {project.description}
            </p>

            <div className="mt-5 flex flex-wrap items-center gap-5">
              <div className="flex items-center gap-2">
                <Avatar
                  name={project.owner.name}
                  size="sm"
                />

                <div>
                  <p className="text-[10px] text-[var(--muted-foreground)]">
                    Owner
                  </p>

                  <p className="text-xs font-medium text-white">
                    {project.owner.name}
                  </p>
                </div>
              </div>

              <div className="h-7 w-px bg-white/[0.06]" />

              <div>
                <p className="text-[10px] text-[var(--muted-foreground)]">
                  Due
                </p>

                <p className="text-xs font-medium text-white">
                  {project.dueDate}
                </p>
              </div>

              <div className="h-7 w-px bg-white/[0.06]" />

              <div>
                <p className="text-[10px] text-[var(--muted-foreground)]">
                  Updated
                </p>

                <p className="text-xs font-medium text-white">
                  {project.updatedAt}
                </p>
              </div>
            </div>
          </div>

          <div className="flex shrink-0 items-center gap-2">
            <Button
              variant="secondary"
              size="sm"
            >
              <Pencil size={14} />
              Edit
            </Button>

            <Button size="sm">
              <Plus size={14} />
              Add task
            </Button>

            <Button
              variant="ghost"
              size="sm"
              className="w-9 px-0"
              aria-label="Project actions"
            >
              <MoreHorizontal size={17} />
            </Button>
          </div>
        </div>

        <div className="mt-6 max-w-xl">
          <div className="mb-2 flex items-center justify-between">
            <span className="text-[10px] uppercase tracking-[0.12em] text-[var(--muted-foreground)]">
              Project progress
            </span>

            <span className="font-mono text-xs text-white">
              {project.progress}%
            </span>
          </div>

          <ProgressBar value={project.progress} />
        </div>
      </div>

      <div className="mx-auto max-w-[1600px] px-4 sm:px-6 lg:px-8">
        <ProjectNavigation
          projectId={project.id}
        />
      </div>
    </div>
  );
}