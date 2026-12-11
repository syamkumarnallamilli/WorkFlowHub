import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { TaskList } from "./TaskList";
import { taskApi, type TaskDto } from "../api";

vi.mock("next/navigation", () => ({
  useParams: () => ({ organizationSlug: "acme" }),
}));

vi.mock("../api", async () => {
  const actual = await vi.importActual<typeof import("../api")>("../api");
  return {
    ...actual,
    taskApi: { listPage: vi.fn(), changeStatus: vi.fn(), assign: vi.fn(), create: vi.fn() },
  };
});

const task = (over: Partial<TaskDto> = {}): TaskDto => ({
  id: 1, projectId: 9, organizationId: 1, createdBy: 1, assignedToUserId: null,
  title: "Write docs", description: null, status: "TODO", priority: "HIGH",
  dueDate: null, version: 3, createdAt: "", updatedAt: "", ...over,
});

const members = [
  { projectMemberId: 1, projectId: 9, userId: 5, username: "pri", firstName: "Priya", lastName: "S", email: "p@x.co", joinedAt: "" },
];

function renderList(props: { privileged: boolean; currentUserId: number }) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={client}>
      <TaskList projectId={9} members={members} {...props} />
    </QueryClientProvider>,
  );
}

beforeEach(() => vi.clearAllMocks());

const page = (content: TaskDto[]) => ({ content, page: 0, size: 20, totalElements: content.length, totalPages: 1 });

describe("TaskList", () => {
  it("offers managers assignment and cancel", async () => {
    vi.mocked(taskApi.listPage).mockResolvedValue(page([task()]));
    renderList({ privileged: true, currentUserId: 1 });
    expect(await screen.findByLabelText("Assignee of Write docs")).toBeInTheDocument();
    expect(screen.getByRole("option", { name: "Cancelled" })).toBeInTheDocument();
  });

  it("lets an assignee move status but not assign or cancel", async () => {
    vi.mocked(taskApi.listPage).mockResolvedValue(page([task({ assignedToUserId: 5 })]));
    renderList({ privileged: false, currentUserId: 5 });
    expect(await screen.findByLabelText("Status of Write docs")).toBeInTheDocument();
    expect(screen.queryByLabelText("Assignee of Write docs")).not.toBeInTheDocument();
    expect(screen.queryByRole("option", { name: "Cancelled" })).not.toBeInTheDocument();
  });

  it("sends the task version when changing status", async () => {
    vi.mocked(taskApi.listPage).mockResolvedValue(page([task({ assignedToUserId: 5 })]));
    vi.mocked(taskApi.changeStatus).mockResolvedValue(task({ status: "IN_PROGRESS", version: 4 }));
    renderList({ privileged: false, currentUserId: 5 });
    await userEvent.selectOptions(await screen.findByLabelText("Status of Write docs"), "IN_PROGRESS");
    await waitFor(() => expect(taskApi.changeStatus).toHaveBeenCalled());
    expect(vi.mocked(taskApi.changeStatus).mock.calls[0][0].version).toBe(3);
  });

  it("shows a friendly message on a version conflict", async () => {
    const { ApiError } = await import("@/lib/api/error");
    vi.mocked(taskApi.listPage).mockResolvedValue(page([task({ assignedToUserId: 5 })]));
    vi.mocked(taskApi.changeStatus).mockRejectedValue(
      new ApiError("conflict", { status: 409, code: "TASK_VERSION_CONFLICT" }),
    );
    renderList({ privileged: false, currentUserId: 5 });
    await userEvent.selectOptions(await screen.findByLabelText("Status of Write docs"), "IN_PROGRESS");
    expect(await screen.findByRole("alert")).toHaveTextContent("Someone else changed this task");
  });

  it("renders an empty state with no tasks", async () => {
    vi.mocked(taskApi.listPage).mockResolvedValue(page([]));
    renderList({ privileged: false, currentUserId: 1 });
    expect(await screen.findByText("No tasks yet")).toBeInTheDocument();
  });
});
