"use client";

import Link from "next/link";
import { useParams, usePathname } from "next/navigation";
import type { NavigationItem } from "@/config/navigation";

interface NavItemProps {
  item: NavigationItem;
  collapsed?: boolean;
  onClick?: () => void;
}

/** Navigation config uses "/workflowhub" as a placeholder prefix for the active organization slug. */
const PLACEHOLDER_PREFIX = "/workflowhub";

export function NavItem({
  item,
  collapsed = false,
  onClick,
}: NavItemProps) {
  const pathname = usePathname();
  const params = useParams<{ organizationSlug?: string }>();
  const slug = params.organizationSlug;

  const href = slug
    ? item.href.replace(PLACEHOLDER_PREFIX, `/${slug}`)
    : item.href;

  const isActive =
    pathname === href || pathname.startsWith(`${href}/`);

  const Icon = item.icon;
  const available = item.available === true && Boolean(slug);

  const base =
    "group flex h-10 items-center gap-3 rounded-xl px-3 text-sm transition-all duration-200";
  const layout = collapsed ? "justify-center px-0" : "";

  if (!available) {
    return (
      <span
        aria-disabled="true"
        title={collapsed ? `${item.label} (coming soon)` : "Coming soon"}
        className={`${base} ${layout} cursor-not-allowed text-[var(--muted-foreground)] opacity-60`}
      >
        <Icon size={17} strokeWidth={1.8} />
        {!collapsed && (
          <>
            <span className="truncate">{item.label}</span>
            <span className="ml-auto rounded-md border border-white/[0.08] px-1.5 py-0.5 text-[9px] uppercase tracking-wider">
              Soon
            </span>
          </>
        )}
      </span>
    );
  }

  return (
    <Link
      href={href}
      onClick={onClick}
      aria-current={isActive ? "page" : undefined}
      title={collapsed ? item.label : undefined}
      className={`${base} ${layout} ${
        isActive
          ? "bg-white/[0.08] text-white shadow-[inset_0_0_0_1px_rgba(255,255,255,0.06)]"
          : "text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
      }`}
    >
      <Icon
        size={17}
        strokeWidth={1.8}
        className={
          isActive
            ? "text-[var(--primary)]"
            : "text-[var(--muted-foreground)] group-hover:text-white"
        }
      />

      {!collapsed && <span className="truncate">{item.label}</span>}
    </Link>
  );
}
