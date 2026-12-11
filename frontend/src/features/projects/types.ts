export type ProjectStatus =
  | "ACTIVE"
  | "PLANNING"
  | "COMPLETED"
  | "ARCHIVED";

export interface Project {
  id: string;
  name: string;
  key: string;
  description: string;
  status: ProjectStatus;
  progress: number;
  owner: {
    id: string;
    name: string;
    email: string;
  };
  memberCount: number;
  taskCount: number;
  completedTaskCount: number;
  updatedAt: string;
    createdAt: string;
    dueDate: string;
}