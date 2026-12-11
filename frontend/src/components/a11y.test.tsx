import { render } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { violationsFor } from "@/test/axe";
import { TextField } from "@/components/forms/TextField";
import { SelectField } from "@/components/forms/SelectField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ConfirmDialog } from "@/components/ui/ConfirmDialog";
import { AuthCard } from "@/components/forms/AuthCard";
import { CommentThread } from "@/features/comments/CommentThread";
import { commentApi } from "@/features/comments/api";

vi.mock("@/features/comments/api", () => ({
  commentApi: { list: vi.fn(), add: vi.fn(), update: vi.fn(), remove: vi.fn() },
}));

describe("accessibility (axe-core, no layout rules)", () => {
  it("form fields have no violations, with and without errors", async () => {
    const { container } = render(
      <form>
        <TextField label="Email" type="email" error="Invalid email address" />
        <TextField label="Name" hint="Your full name" />
        <SelectField label="Role" options={[{ value: "a", label: "A" }]} placeholder="Select…" />
        <FormAlert>Something failed</FormAlert>
      </form>,
    );
    expect(await violationsFor(container)).toEqual([]);
  });

  it("auth card has a single h1 and no violations", async () => {
    const { container } = render(
      <AuthCard title="Welcome back" description="Sign in">
        <TextField label="Email" />
      </AuthCard>,
    );
    expect(container.querySelectorAll("h1")).toHaveLength(1);
    expect(await violationsFor(container)).toEqual([]);
  });

  it("confirm dialog is announced as a dialog with a name", async () => {
    render(
      <ConfirmDialog open title="Remove?" description="Are you sure?" confirmLabel="Remove" onConfirm={() => {}} onClose={() => {}} />,
    );
    expect(await violationsFor(document.body)).toEqual([]);
  });

  it("comment thread has labelled inputs and no violations", async () => {
    vi.mocked(commentApi.list).mockResolvedValue({
      content: [
        { id: 1, taskId: 2, userId: 3, authorName: "Priya S", content: "Looks good", createdAt: "2026-11-20T10:00:00", updatedAt: "2026-11-20T10:00:00" },
      ],
      page: 0, size: 50, totalElements: 1, totalPages: 1,
    });
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    const { container, findByText } = render(
      <QueryClientProvider client={client}>
        <CommentThread projectId={1} taskId={2} currentUserId={3} canModerate={false} />
      </QueryClientProvider>,
    );
    await findByText("Looks good");
    expect(await violationsFor(container)).toEqual([]);
  });
});
