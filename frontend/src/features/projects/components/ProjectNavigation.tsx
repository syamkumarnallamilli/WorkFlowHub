"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  Activity,
  CheckSquare,
  LayoutDashboard,
  Users,
  UsersRound,
} from "lucide-react";

interface ProjectNavigationProps {
  projectId: string;
}

const tabs = [
  {
    label: "Overview",
    path: "",
    icon: LayoutDashboard,
  },
  {
    label: "Tasks",
    path: "/tasks",
    icon: CheckSquare,
  },
  {
    label: "Members",
    path: "/members",
    icon: Users,
  },
  {
    label: "Teams",
    path: "/teams",
    icon: UsersRound,
  },
  {
    label: "Activity",
    path: "/activity",
    icon: Activity,
  },
];

export function ProjectNavigation({
  projectId,
}: ProjectNavigationProps) {
  const pathname = usePathname();

  const basePath =
    `/workflowhub/projects/${projectId}`;

  return (
    <nav className="flex min-w-0 items-center gap-1 overflow-x-auto border-b border-white/[0.06]">
      {tabs.map((tab) => {
        const href = `${basePath}${tab.path}`;

        const active =
          tab.path === ""
            ? pathname === basePath ||
              pathname === `${basePath}/`
            : pathname.startsWith(href);

        const Icon = tab.icon;

        return (
          <Link
            key={tab.label}
            href={href}
            className={`
              relative flex h-11 shrink-0 items-center gap-2
              px-3 text-xs font-medium
              transition-colors
              ${
                active
                  ? "text-white"
                  : "text-[var(--muted)] hover:text-white"
              }
            `}
          >
            <Icon size={14} />

            {tab.label}

            {active && (
              <span className="absolute inset-x-2 bottom-0 h-px bg-[var(--primary)] shadow-[0_0_10px_rgba(124,140,255,0.5)]" />
            )}
          </Link>
        );
      })}
    </nav>
  );
}