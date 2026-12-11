export interface WorkspaceOrganization {
  id: string;
  name: string;
  slug: string;
  plan: string;
}

export interface WorkspaceUser {
  id: string;
  name: string;
  email: string;
  role: string;
  initials: string;
}

export interface WorkspaceNotification {
  id: string;
  title: string;
  description: string;
  time: string;
  unread: boolean;
}

export const currentOrganization: WorkspaceOrganization = {
  id: "org_001",
  name: "WorkFlowHub",
  slug: "workflowhub",
  plan: "Professional",
};

export const organizations: WorkspaceOrganization[] = [
  {
    id: "org_001",
    name: "WorkFlowHub",
    slug: "workflowhub",
    plan: "Professional",
  },
  {
    id: "org_002",
    name: "Acme Technologies",
    slug: "acme-technologies",
    plan: "Business",
  },
  {
    id: "org_003",
    name: "Nexus Labs",
    slug: "nexus-labs",
    plan: "Starter",
  },
];

export const currentUser: WorkspaceUser = {
  id: "usr_001",
  name: "Syam Kumar",
  email: "syam@example.com",
  role: "Organization Admin",
  initials: "SK",
};

export const notifications: WorkspaceNotification[] = [
  {
    id: "notification_001",
    title: "Task assigned to you",
    description: "Implement authentication flow",
    time: "5 min ago",
    unread: true,
  },
  {
    id: "notification_002",
    title: "Project updated",
    description: "Website Redesign changed to 72%",
    time: "24 min ago",
    unread: true,
  },
  {
    id: "notification_003",
    title: "New comment",
    description: "Alex commented on Dashboard redesign",
    time: "1 hr ago",
    unread: false,
  },
  {
    id: "notification_004",
    title: "Invitation accepted",
    description: "Rahul joined the Engineering team",
    time: "3 hrs ago",
    unread: false,
  },
];