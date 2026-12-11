import { describe, expect, it } from "vitest";
import { parseSkills } from "./api";

describe("parseSkills", () => {
  it("trims, drops empties and removes exact duplicates", () => {
    expect(parseSkills(" Java ,React,, React ,  ")).toEqual(["Java", "React"]);
  });
  it("returns an empty list for blank input", () => {
    expect(parseSkills("  ,  ")).toEqual([]);
  });
});
