import { describe, expect, it } from "vitest";
import { allowedNextStatuses } from "./api";

describe("allowedNextStatuses (mirrors backend transition table)", () => {
  it("lets an assignee move work forward but not cancel", () => {
    expect(allowedNextStatuses("TODO", false)).toEqual(["IN_PROGRESS"]);
    expect(allowedNextStatuses("IN_PROGRESS", false)).toEqual(["TODO", "IN_REVIEW", "DONE"]);
    expect(allowedNextStatuses("IN_REVIEW", false)).toEqual(["IN_PROGRESS", "DONE"]);
  });

  it("does not let an assignee reopen done or cancelled tasks", () => {
    expect(allowedNextStatuses("DONE", false)).toEqual([]);
    expect(allowedNextStatuses("CANCELLED", false)).toEqual([]);
  });

  it("lets managers cancel and reopen", () => {
    expect(allowedNextStatuses("TODO", true)).toEqual(["IN_PROGRESS", "CANCELLED"]);
    expect(allowedNextStatuses("DONE", true)).toEqual(["IN_PROGRESS"]);
    expect(allowedNextStatuses("CANCELLED", true)).toEqual(["TODO"]);
  });
});
