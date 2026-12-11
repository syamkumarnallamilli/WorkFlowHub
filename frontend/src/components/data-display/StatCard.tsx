import { Surface } from "@/components/ui/Surface";

interface StatCardProps {
  label: string;
  value: string | number;
  description?: string;
  trend?: string;
}

export function StatCard({
  label,
  value,
  description,
  trend,
}: StatCardProps) {
  return (
    <Surface className="p-5">
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className="text-sm text-[var(--muted)]">
            {label}
          </p>

          <p className="mt-2 text-3xl font-semibold tracking-tight">
            {value}
          </p>
        </div>

        {trend && (
          <span className="rounded-full bg-emerald-400/10 px-2 py-1 text-xs font-medium text-emerald-300">
            {trend}
          </span>
        )}
      </div>

      {description && (
        <p className="mt-3 text-xs text-[var(--muted-foreground)]">
          {description}
        </p>
      )}
    </Surface>
  );
}