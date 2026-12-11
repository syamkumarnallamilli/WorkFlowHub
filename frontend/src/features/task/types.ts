export type TaskStatus =
  | "TODO"
  | "IN_PROGRESS"
  | "IN_REVIEW"
  | "DONE";

export type TaskPriority =
  | "LOW"
  | "MEDIUM"
  | "HIGH"
  | "URGENT";

export interface TaskAssignee {
  id: string;
  name: string;
  email: string;
}

export interface Task {
  id: string;

  projectId: string;

  taskKey: string;
  title: string;
  description: string;

  status: TaskStatus;
  priority: TaskPriority;

  assignee: TaskAssignee | null;

  dueDate: string | null;

  commentCount: number;

  createdAt: string;
  updatedAt: string;
}