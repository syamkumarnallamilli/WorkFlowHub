interface BadgeProps {
  children: React.ReactNode;
  variant?:
    | "default"
    | "success"
    | "warning"
    | "danger"
    | "info";
}

export function Badge({
  children,
  variant = "default",
}: BadgeProps) {
  const styles = {
    default:
      "bg-white/[0.06] text-[var(--muted)] border-white/[0.08]",
    success:
      "bg-emerald-400/10 text-emerald-300 border-emerald-400/15",
    warning:
      "bg-amber-400/10 text-amber-300 border-amber-400/15",
    danger:
      "bg-rose-400/10 text-rose-300 border-rose-400/15",
    info:
      "bg-sky-400/10 text-sky-300 border-sky-400/15",
  };

  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-1 text-xs font-medium ${styles[variant]}`}
    >
      {children}
    </span>
  );
}