import {
  CheckCircle2,
  CircleDashed,
  Users,
  ListTodo,
} from "lucide-react";

import { Surface } from "@/components/ui/Surface";

interface ProjectMetricsProps {
  taskCount: number;
  completedTaskCount: number;
  memberCount: number;
  progress: number;
}

export function ProjectMetrics({
  taskCount,
  completedTaskCount,
  memberCount,
  progress,
}: ProjectMetricsProps) {
  const metrics = [
    {
      label: "Total tasks",
      value: taskCount,
      icon: ListTodo,
      description: "Across this project",
    },
    {
      label: "Completed",
      value: completedTaskCount,
      icon: CheckCircle2,
      description: `${progress}% project progress`,
    },
    {
      label: "Remaining",
      value: taskCount - completedTaskCount,
      icon: CircleDashed,
      description: "Tasks still in progress",
    },
    {
      label: "Members",
      value: memberCount,
      icon: Users,
      description: "People working on project",
    },
  ];

  return (
    <div className="grid grid-cols-2 gap-3 xl:grid-cols-4">
      {metrics.map((metric) => {
        const Icon = metric.icon;

        return (
          <Surface
            key={metric.label}
            className="p-4 sm:p-5"
          >
            <div className="flex items-start justify-between">
              <div>
                <p className="text-xs text-[var(--muted)]">
                  {metric.label}
                </p>

                <p className="mt-2 text-2xl font-semibold tracking-tight text-white">
                  {metric.value}
                </p>
              </div>

              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-white/[0.05]">
                <Icon
                  size={15}
                  className="text-[var(--muted)]"
                />
              </div>
            </div>

            <p className="mt-3 text-[10px] text-[var(--muted-foreground)]">
              {metric.description}
            </p>
          </Surface>
        );
      })}
    </div>
  );
}