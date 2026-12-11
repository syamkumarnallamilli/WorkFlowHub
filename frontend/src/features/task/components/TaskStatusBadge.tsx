import { Badge } from "@/components/ui/Badge";
import {
  taskStatusLabels,
} from "@/mocks/task";
import type { TaskStatus } from "../types";

interface TaskStatusBadgeProps {
  status: TaskStatus;
}

export function TaskStatusBadge({
  status,
}: TaskStatusBadgeProps) {
  const variant =
    status === "DONE"
      ? "success"
      : status === "IN_PROGRESS"
        ? "info"
        : status === "IN_REVIEW"
          ? "warning"
          : "default";

  return (
    <Badge variant={variant}>
      {taskStatusLabels[status]}
    </Badge>
  );
}