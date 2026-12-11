interface AvatarProps {
  name: string;
  src?: string;
  size?: "sm" | "md" | "lg";
}

export function Avatar({
  name,
  src,
  size = "md",
}: AvatarProps) {
  const initials = name
    .split(" ")
    .map((part) => part[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();

  const sizes = {
    sm: "h-7 w-7 text-[10px]",
    md: "h-9 w-9 text-xs",
    lg: "h-12 w-12 text-sm",
  };

  return (
    <div
      className={`relative flex shrink-0 items-center justify-center overflow-hidden rounded-full border border-white/10 bg-[var(--surface-elevated)] font-semibold text-[var(--foreground)] ${sizes[size]}`}
      title={name}
    >
      {src ? (
        <img
          src={src}
          alt={name}
          className="h-full w-full object-cover"
        />
      ) : (
        initials
      )}
    </div>
  );
}