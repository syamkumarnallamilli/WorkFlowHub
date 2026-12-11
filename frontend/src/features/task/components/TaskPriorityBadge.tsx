import { Badge } from "@/components/ui/Badge";
import {
  taskPriorityLabels,
} from "@/mocks/task";
import type { TaskPriority } from "../types";

interface TaskPriorityBadgeProps {
  priority: TaskPriority;
}

export function TaskPriorityBadge({
  priority,
}: TaskPriorityBadgeProps) {
  const variant =
    priority === "URGENT"
      ? "danger"
      : priority === "HIGH"
        ? "warning"
        : priority === "MEDIUM"
          ? "info"
          : "default";

  return (
    <Badge variant={variant}>
      {taskPriorityLabels[priority]}
    </Badge>
  );
}