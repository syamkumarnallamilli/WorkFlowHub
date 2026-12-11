interface SurfaceProps {
  children: React.ReactNode;
  className?: string;
  glow?: boolean;
}

export function Surface({
  children,
  className = "",
  glow = false,
}: SurfaceProps) {
  return (
    <div
      className={`
        relative overflow-hidden rounded-2xl
        border border-[var(--border)]
        bg-[var(--surface)]
        ${glow ? "shadow-[0_0_60px_rgba(124,140,255,0.06)]" : ""}
        ${className}
      `}
    >
      {glow && (
        <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_top_right,rgba(124,140,255,0.08),transparent_35%)]" />
      )}

      <div className="relative">
        {children}
      </div>
    </div>
  );
}