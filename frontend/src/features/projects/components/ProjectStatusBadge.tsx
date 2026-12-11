import { Badge } from "@/components/ui/Badge";
import type { ProjectStatus } from "../types";

interface ProjectStatusBadgeProps {
  status: ProjectStatus;
}

const statusConfig: Record<
  ProjectStatus,
  {
    label: string;
    variant:
      | "default"
      | "success"
      | "warning"
      | "danger"
      | "info";
  }
> = {
  ACTIVE: {
    label: "Active",
    variant: "success",
  },

  PLANNING: {
    label: "Planning",
    variant: "info",
  },

  COMPLETED: {
    label: "Completed",
    variant: "default",
  },

  ARCHIVED: {
    label: "Archived",
    variant: "warning",
  },
};

export function ProjectStatusBadge({
  status,
}: ProjectStatusBadgeProps) {
  const config = statusConfig[status];

  return (
    <Badge variant={config.variant}>
      {config.label}
    </Badge>
  );
}