import type {
  Task,
  TaskPriority,
  TaskStatus,
} from "@/features/task/types";

export const tasks: Task[] = [
  {
    id: "task-001",
    projectId: "project-001",
    taskKey: "NAV-101",
    title: "Implement live bus tracking dashboard",
    description:
      "Build the live monitoring interface for tracking active school buses.",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assignee: {
      id: "user-001",
      name: "Syam Kumar",
      email: "syam@example.com",
    },
    dueDate: "Nov 08, 2026",
    commentCount: 8,
    createdAt: "Oct 20, 2026",
    updatedAt: "2 hours ago",
  },

  {
    id: "task-002",
    projectId: "project-001",
    taskKey: "NAV-102",
    title: "Create route assignment workflow",
    description:
      "Allow transport managers to assign students and buses to routes.",
    status: "IN_REVIEW",
    priority: "HIGH",
    assignee: {
      id: "user-002",
      name: "Rahul Sharma",
      email: "rahul@example.com",
    },
    dueDate: "Nov 05, 2026",
    commentCount: 5,
    createdAt: "Oct 18, 2026",
    updatedAt: "4 hours ago",
  },

  {
    id: "task-003",
    projectId: "project-001",
    taskKey: "NAV-103",
    title: "Improve student bulk upload validation",
    description:
      "Add validation and useful error feedback for bulk student imports.",
    status: "DONE",
    priority: "MEDIUM",
    assignee: {
      id: "user-003",
      name: "Ananya Rao",
      email: "ananya@example.com",
    },
    dueDate: "Oct 30, 2026",
    commentCount: 11,
    createdAt: "Oct 10, 2026",
    updatedAt: "Yesterday",
  },

  {
    id: "task-004",
    projectId: "project-001",
    taskKey: "NAV-104",
    title: "Add driver profile management",
    description:
      "Create profile management screens for transport drivers.",
    status: "TODO",
    priority: "MEDIUM",
    assignee: null,
    dueDate: "Nov 14, 2026",
    commentCount: 2,
    createdAt: "Oct 27, 2026",
    updatedAt: "Yesterday",
  },

  {
    id: "task-005",
    projectId: "project-001",
    taskKey: "NAV-105",
    title: "Optimize live tracking map rendering",
    description:
      "Improve map rendering performance when many buses are active.",
    status: "IN_PROGRESS",
    priority: "URGENT",
    assignee: {
      id: "user-004",
      name: "Vikram Reddy",
      email: "vikram@example.com",
    },
    dueDate: "Nov 03, 2026",
    commentCount: 14,
    createdAt: "Oct 22, 2026",
    updatedAt: "1 hour ago",
  },

  {
    id: "task-006",
    projectId: "project-002",
    taskKey: "CLK-201",
    title: "Build attendance summary dashboard",
    description:
      "Create the organization attendance overview with daily and weekly metrics.",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assignee: {
      id: "user-002",
      name: "Rahul Sharma",
      email: "rahul@example.com",
    },
    dueDate: "Nov 10, 2026",
    commentCount: 7,
    createdAt: "Oct 21, 2026",
    updatedAt: "3 hours ago",
  },

  {
    id: "task-007",
    projectId: "project-002",
    taskKey: "CLK-202",
    title: "Implement shift scheduling",
    description:
      "Allow managers to create and assign employee shifts.",
    status: "TODO",
    priority: "HIGH",
    assignee: {
      id: "user-005",
      name: "Priya Nair",
      email: "priya@example.com",
    },
    dueDate: "Nov 18, 2026",
    commentCount: 4,
    createdAt: "Oct 25, 2026",
    updatedAt: "Yesterday",
  },

  {
    id: "task-008",
    projectId: "project-002",
    taskKey: "CLK-203",
    title: "Add employee status filters",
    description:
      "Add filtering by active, inactive and pending employee states.",
    status: "DONE",
    priority: "LOW",
    assignee: {
      id: "user-003",
      name: "Ananya Rao",
      email: "ananya@example.com",
    },
    dueDate: "Oct 29, 2026",
    commentCount: 3,
    createdAt: "Oct 15, 2026",
    updatedAt: "2 days ago",
  },

  {
    id: "task-009",
    projectId: "project-003",
    taskKey: "CPR-301",
    title: "Redesign customer onboarding flow",
    description:
      "Improve the onboarding experience for new organization customers.",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assignee: {
      id: "user-003",
      name: "Ananya Rao",
      email: "ananya@example.com",
    },
    dueDate: "Nov 22, 2026",
    commentCount: 9,
    createdAt: "Oct 28, 2026",
    updatedAt: "5 hours ago",
  },

  {
    id: "task-010",
    projectId: "project-003",
    taskKey: "CPR-302",
    title: "Create customer profile layout",
    description:
      "Design the new customer profile information architecture.",
    status: "TODO",
    priority: "MEDIUM",
    assignee: null,
    dueDate: "Nov 25, 2026",
    commentCount: 1,
    createdAt: "Oct 29, 2026",
    updatedAt: "Yesterday",
  },

  {
    id: "task-011",
    projectId: "project-004",
    taskKey: "BAL-401",
    title: "Build operations overview",
    description:
      "Create the operations dashboard for monitoring workflow activity.",
    status: "IN_PROGRESS",
    priority: "URGENT",
    assignee: {
      id: "user-004",
      name: "Vikram Reddy",
      email: "vikram@example.com",
    },
    dueDate: "Nov 06, 2026",
    commentCount: 13,
    createdAt: "Oct 17, 2026",
    updatedAt: "30 minutes ago",
  },

  {
    id: "task-012",
    projectId: "project-004",
    taskKey: "BAL-402",
    title: "Add resource allocation workflow",
    description:
      "Allow managers to allocate operational resources to work items.",
    status: "IN_REVIEW",
    priority: "HIGH",
    assignee: {
      id: "user-001",
      name: "Syam Kumar",
      email: "syam@example.com",
    },
    dueDate: "Nov 12, 2026",
    commentCount: 6,
    createdAt: "Oct 23, 2026",
    updatedAt: "2 hours ago",
  },

  {
    id: "task-013",
    projectId: "project-005",
    taskKey: "MOB-501",
    title: "Implement mobile navigation",
    description:
      "Create the responsive navigation experience for mobile users.",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assignee: {
      id: "user-005",
      name: "Priya Nair",
      email: "priya@example.com",
    },
    dueDate: "Nov 16, 2026",
    commentCount: 5,
    createdAt: "Oct 26, 2026",
    updatedAt: "6 hours ago",
  },

  {
    id: "task-014",
    projectId: "project-005",
    taskKey: "MOB-502",
    title: "Optimize mobile task cards",
    description:
      "Improve task card layout and interactions for smaller screens.",
    status: "TODO",
    priority: "MEDIUM",
    assignee: null,
    dueDate: "Nov 20, 2026",
    commentCount: 2,
    createdAt: "Oct 30, 2026",
    updatedAt: "Today",
  },

  {
    id: "task-015",
    projectId: "project-006",
    taskKey: "MIG-601",
    title: "Validate migrated project records",
    description:
      "Verify migrated project data against the legacy reporting system.",
    status: "DONE",
    priority: "HIGH",
    assignee: {
      id: "user-006",
      name: "Arjun Mehta",
      email: "arjun@example.com",
    },
    dueDate: "Oct 20, 2026",
    commentCount: 10,
    createdAt: "Sep 15, 2026",
    updatedAt: "Oct 24, 2026",
  },
];

export const taskStatusLabels: Record<TaskStatus, string> = {
  TODO: "To Do",
  IN_PROGRESS: "In Progress",
  IN_REVIEW: "In Review",
  DONE: "Done",
};

export const taskPriorityLabels: Record<
  TaskPriority,
  string
> = {
  LOW: "Low",
  MEDIUM: "Medium",
  HIGH: "High",
  URGENT: "Urgent",
};