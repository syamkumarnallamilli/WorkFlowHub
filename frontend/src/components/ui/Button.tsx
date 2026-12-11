"use client";

import type { ButtonHTMLAttributes } from "react";

interface ButtonProps
  extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?:
    | "primary"
    | "secondary"
    | "ghost"
    | "danger";
  size?: "sm" | "md" | "lg";
}

export function Button({
  variant = "primary",
  size = "md",
  className = "",
  children,
  ...props
}: ButtonProps) {
  const base =
    "inline-flex items-center justify-center gap-2 rounded-xl font-medium transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/40 disabled:pointer-events-none disabled:opacity-50";

  const variants = {
    primary:
      "bg-[var(--primary)] text-white shadow-[0_0_24px_rgba(124,140,255,0.18)] hover:brightness-110",
    secondary:
      "border border-[var(--border)] bg-[var(--surface-elevated)] text-[var(--foreground)] hover:bg-[var(--surface-hover)]",
    ghost:
      "text-[var(--muted)] hover:bg-[var(--surface-hover)] hover:text-[var(--foreground)]",
    danger:
      "bg-[var(--danger)] text-white hover:brightness-110",
  };

  const sizes = {
    sm: "h-8 px-3 text-xs",
    md: "h-10 px-4 text-sm",
    lg: "h-11 px-5 text-sm",
  };

  return (
    <button
      className={`${base} ${variants[variant]} ${sizes[size]} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
}