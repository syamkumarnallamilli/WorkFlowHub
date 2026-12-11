'use client'
import {
  Activity,
  Bell,
  BriefcaseBusiness,
  CheckSquare,
  FolderKanban,
  LayoutDashboard,
  Settings,
  Users,
  UsersRound,
} from "lucide-react";

export interface NavigationItem {
  label: string;
  href: string;
  icon: typeof LayoutDashboard;
  description?: string;
  /** false = the backend/screen does not exist yet; rendered as a disabled "Soon" item. */
  available?: boolean;
}

export const primaryNavigation: NavigationItem[] = [
  {
    label: "Overview",
    href: "/workflowhub/overview",
    available: true,
    icon: LayoutDashboard,
    description: "Workspace overview",
  },
  {
    label: "My Work",
    href: "/workflowhub/my-work",
    available: true,
    icon: BriefcaseBusiness,
    description: "Tasks assigned to you",
  },
  {
    label: "Projects",
    href: "/workflowhub/projects",
    available: true,
    icon: FolderKanban,
    description: "Projects and delivery",
  },
  {
    label: "Tasks",
    href: "/workflowhub/tasks",
    icon: CheckSquare,
    description: "Task management",
  },
  {
    label: "Members",
    href: "/workflowhub/members",
    available: true,
    icon: Users,
    description: "Organization members",
  },
  {
    label: "Teams",
    href: "/workflowhub/teams",
    available: true,
    icon: UsersRound,
    description: "Teams and groups",
  },
  {
    label: "Activity",
    href: "/workflowhub/activity",
    icon: Activity,
    description: "Workspace activity",
  },
];
export const secondaryNavigation: NavigationItem[] = [
  {
    label: "Notifications",
    href: "/workflowhub/notifications",
    available: true,
    icon: Bell,
  },
  {
    label: "Settings",
    href: "/workflowhub/settings/organization",
    available: true,
    icon: Settings,
  },
];