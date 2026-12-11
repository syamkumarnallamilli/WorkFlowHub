import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { TextField } from "./TextField";

describe("TextField", () => {
  it("associates the label and exposes errors accessibly", () => {
    render(<TextField label="Email" error="Invalid email address" defaultValue="x" />);
    const input = screen.getByLabelText("Email");
    expect(input).toHaveAttribute("aria-invalid", "true");
    expect(screen.getByRole("alert")).toHaveTextContent("Invalid email address");
    expect(input.getAttribute("aria-describedby")).toBeTruthy();
  });

  it("shows the hint only when there is no error", () => {
    const { rerender } = render(<TextField label="Slug" hint="Used in the URL" />);
    expect(screen.getByText("Used in the URL")).toBeInTheDocument();
    rerender(<TextField label="Slug" hint="Used in the URL" error="Taken" />);
    expect(screen.queryByText("Used in the URL")).not.toBeInTheDocument();
  });
});
