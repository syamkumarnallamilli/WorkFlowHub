import axe from "axe-core";

/** Runs axe-core on a rendered container and returns readable violations. */
export async function violationsFor(container: HTMLElement) {
  const results = await axe.run(container, {
    // jsdom has no layout engine, so colour contrast cannot be evaluated here.
    rules: {
      "color-contrast": { enabled: false },
      // Page-level landmark rule: not meaningful for an isolated component.
      region: { enabled: false },
    },
  });
  return results.violations.map(
    (v) => `${v.id}: ${v.help} (${v.nodes.map((n) => n.target.join(" ")).join(", ")})`,
  );
}
