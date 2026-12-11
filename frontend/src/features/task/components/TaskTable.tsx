"use client";

import {
  Eye,
  Pencil,
  Trash2,
} from "lucide-react";
import { useRouter } from "next/navigation";

import { Avatar } from "@/components/ui/Avatar";
import {
  DataTable,
  type ColumnDef,
  type RowAction,
} from "@/components/data-display/DataTable";

import { TaskPriorityBadge } from "./TaskPriorityBadge";
import { TaskStatusBadge } from "./TaskStatusBadge";

import type { Task } from "../types";

interface TaskTableProps {
  tasks: Task[];
}

export function TaskTable({
  tasks,
}: TaskTableProps) {
  const router = useRouter();

  const columns: ColumnDef<Task>[] = [
    {
      id: "task",
      header: "Task",
      accessor: (task) => task.title,
      sortable: true,
      className: "min-w-[320px]",

      cell: (task) => (
        <div className="min-w-0">
          <button
            type="button"
            onClick={() =>
              router.push(
                `/workflowhub/projects/${task.projectId}/tasks/${task.id}`,
              )
            }
            className="block max-w-[360px] truncate text-left text-sm font-medium text-white transition-colors hover:text-[var(--primary)]"
          >
            {task.title}
          </button>

          <div className="mt-1 flex items-center gap-2">
            <span className="font-mono text-[10px] text-[var(--primary)]">
              {task.taskKey}
            </span>

            <span className="truncate text-xs text-[var(--muted)]">
              {task.description}
            </span>
          </div>
        </div>
      ),
    },

    {
      id: "project",
      header: "Project",
      accessorKey: "projectId",
      sortable: true,

      cell: (task) => (
        <span className="font-mono text-xs text-[var(--muted)]">
          {task.taskKey.split("-")[0]}
        </span>
      ),
    },

    {
      id: "status",
      header: "Status",
      accessorKey: "status",
      sortable: true,

      cell: (task) => (
        <TaskStatusBadge status={task.status} />
      ),
    },

    {
      id: "priority",
      header: "Priority",
      accessorKey: "priority",
      sortable: true,

      cell: (task) => (
        <TaskPriorityBadge
          priority={task.priority}
        />
      ),
    },

    {
      id: "assignee",
      header: "Assignee",
      accessor: (task) =>
        task.assignee?.name ?? "",
      sortable: true,

      cell: (task) =>
        task.assignee ? (
          <div className="flex items-center gap-2.5">
            <Avatar
              name={task.assignee.name}
              size="sm"
            />

            <div className="min-w-0">
              <p className="truncate text-xs font-medium text-white">
                {task.assignee.name}
              </p>

              <p className="truncate text-[10px] text-[var(--muted-foreground)]">
                {task.assignee.email}
              </p>
            </div>
          </div>
        ) : (
          <span className="text-xs text-[var(--muted-foreground)]">
            Unassigned
          </span>
        ),
    },

    {
      id: "dueDate",
      header: "Due",
      accessorKey: "dueDate",
      sortable: true,

      cell: (task) => (
        <span className="whitespace-nowrap text-xs text-[var(--muted)]">
          {task.dueDate ?? "No due date"}
        </span>
      ),
    },

    {
      id: "comments",
      header: "Comments",
      accessorKey: "commentCount",
      sortable: true,

      cell: (task) => (
        <span className="font-mono text-xs text-[var(--muted)]">
          {task.commentCount}
        </span>
      ),
    },

    {
      id: "updated",
      header: "Updated",
      accessorKey: "updatedAt",
      sortable: true,

      cell: (task) => (
        <span className="whitespace-nowrap text-xs text-[var(--muted)]">
          {task.updatedAt}
        </span>
      ),
    },
  ];

  const actions: RowAction<Task>[] = [
    {
      id: "view",
      label: "View task",
      icon: Eye,

      onClick: (task) => {
        router.push(
          `/workflowhub/projects/${task.projectId}/tasks/${task.id}`,
        );
      },
    },

    {
      id: "edit",
      label: "Edit task",
      icon: Pencil,

      onClick: (task) => {
        console.log(
          "Edit task:",
          task.id,
        );
      },
    },

    {
      id: "delete",
      label: "Delete task",
      icon: Trash2,
      destructive: true,

      onClick: (task) => {
        console.log(
          "Delete task:",
          task.id,
        );
      },
    },
  ];

  return (
    <DataTable
      data={tasks}
      columns={columns}
      actions={actions}
      getRowId={(task) => task.id}
      selectable
    />
  );
}