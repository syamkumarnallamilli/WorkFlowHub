import type { Project } from "@/features/projects/types";

export const projects: Project[] = [
  {
    id: "project-001",
    name: "Navigster Transport Platform",
    key: "NAV",
    description:
      "School transportation management and live tracking platform.",
    status: "ACTIVE",
    progress: 72,
    owner: {
      id: "user-001",
      name: "Syam Kumar",
      email: "syam@example.com",
    },
    memberCount: 12,
    taskCount: 86,
    completedTaskCount: 62,
    updatedAt: "2 hours ago",
        createdAt: "Oct 12, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-002",
    name: "ClockIn Workforce",
    key: "CLK",
    description:
      "Employee attendance, workforce tracking and operational workflows.",
    status: "ACTIVE",
    progress: 58,
    owner: {
      id: "user-002",
      name: "Rahul Sharma",
      email: "rahul@example.com",
    },
    memberCount: 8,
    taskCount: 54,
    completedTaskCount: 31,
    updatedAt: "5 hours ago",
      createdAt: "Sep 28, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-003",
    name: "Customer Portal Redesign",
    key: "CPR",
    description:
      "Redesign of the customer-facing portal and onboarding experience.",
    status: "PLANNING",
    progress: 18,
    owner: {
      id: "user-003",
      name: "Ananya Rao",
      email: "ananya@example.com",
    },
    memberCount: 6,
    taskCount: 28,
    completedTaskCount: 5,
    updatedAt: "Yesterday",
      createdAt: "Oct 26, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-004",
    name: "Balancers Operations",
    key: "BAL",
    description:
      "Internal operations platform for workflow and resource management.",
    status: "ACTIVE",
    progress: 84,
    owner: {
      id: "user-004",
      name: "Vikram Reddy",
      email: "vikram@example.com",
    },
    memberCount: 15,
    taskCount: 104,
    completedTaskCount: 87,
    updatedAt: "Yesterday",
      createdAt: "Aug 17, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-005",
    name: "Mobile Experience",
    key: "MOB",
    description:
      "Mobile-first experience for organization members and managers.",
    status: "PLANNING",
    progress: 32,
    owner: {
      id: "user-005",
      name: "Priya Nair",
      email: "priya@example.com",
    },
    memberCount: 9,
    taskCount: 41,
    completedTaskCount: 13,
    updatedAt: "2 days ago",
      createdAt: "Oct 18, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-006",
    name: "Legacy Migration",
    key: "MIG",
    description:
      "Migration of legacy workflow data into the new platform.",
    status: "COMPLETED",
    progress: 100,
    owner: {
      id: "user-006",
      name: "Arjun Mehta",
      email: "arjun@example.com",
    },
    memberCount: 7,
    taskCount: 67,
    completedTaskCount: 67,
    updatedAt: "Oct 24, 2026",
      createdAt: "Jul 04, 2026",
     dueDate: "Nov 28, 2026",
  },

  {
    id: "project-007",
    name: "Old Reporting System",
    key: "RPT",
    description:
      "Previous reporting workspace retained for historical reference.",
    status: "ARCHIVED",
    progress: 100,
    owner: {
      id: "user-002",
      name: "Rahul Sharma",
      email: "rahul@example.com",
    },
    memberCount: 4,
    taskCount: 32,
      completedTaskCount: 32,
     dueDate: "Nov 28, 2026",
    updatedAt: "Aug 10, 2026",
    createdAt: "May 11, 2026",
  },
];