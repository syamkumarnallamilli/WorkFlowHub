"use client";

import Link from "next/link";
import { useParams, usePathname } from "next/navigation";

const TABS = [
  { path: "profile", label: "My profile" },
  { path: "organization", label: "Organization" },
];

export function SettingsTabs() {
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const pathname = usePathname();

  return (
    <nav aria-label="Settings" className="mb-6 flex gap-2 border-b border-white/[0.06]">
      {TABS.map((tab) => {
        const href = `/${organizationSlug}/settings/${tab.path}`;
        const active = pathname === href;
        return (
          <Link
            key={tab.path}
            href={href}
            aria-current={active ? "page" : undefined}
            className={`-mb-px border-b-2 px-3 py-2 text-sm ${
              active
                ? "border-[var(--primary)] text-white"
                : "border-transparent text-[var(--muted)] hover:text-white"
            }`}
          >
            {tab.label}
          </Link>
        );
      })}
    </nav>
  );
}
