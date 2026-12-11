import { describe, expect, it } from "vitest";
import { safeNext } from "./navigation";

describe("safeNext", () => {
  it("accepts same-site paths", () => {
    expect(safeNext("/invitations/abc")).toBe("/invitations/abc");
  });
  it("rejects open-redirect attempts", () => {
    for (const bad of ["https://evil.test", "//evil.test", "/\\evil.test", "javascript:alert(1)", "", null, undefined]) {
      expect(safeNext(bad as string | null | undefined)).toBeNull();
    }
  });
});
