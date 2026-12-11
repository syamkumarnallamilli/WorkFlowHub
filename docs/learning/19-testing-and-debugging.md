# 19 — Testing and Debugging

## 1. What it means
What was actually tested, how, and what was found.

## 2. Why WorkFlowHub needs it
Tests turned up a real Dialog accessibility gap and four real layout bugs.

## 3. Real feature where it is used
Frontend unit/component/axe tests, headless-Firefox responsive checks, a javac harness for the state machine.

## 4. Source files
- `src/lib/api/Client.test.ts`
- `src/components/a11y.test.tsx`
- `src/components/ui/Dialog.test.tsx`
- `e2e/responsive.py`
- `backend/src/test/java/.../TaskStatusTransitionsTest.java`

## 5. Code from the project
```tsx
// frontend/src/components/ui/Dialog.test.tsx
  it("keeps Tab focus inside the dialog", async () => {
    render(
      <Dialog open onClose={() => {}} title="T">
        <button type="button">First</button>
        <button type="button">Last</button>
      </Dialog>,
    );
    const close = screen.getByRole("button", { name: "Close dialog" });
    const last = screen.getByRole("button", { name: "Last" });
    last.focus();
    await userEvent.tab();
    expect(close).toHaveFocus();
```

## 6. How the code works internally
Unit tests mock `fetch`; axe-core runs on rendered fragments; the responsive script loads each screen in iframes of 320…1440 px in real Firefox and fails on horizontal overflow. Backend integration tests do not exist yet.

## 7. Common mistakes
- Counting a test as proof when its environment cannot run the code.
- Testing implementation details.
- Skipping negative and permission cases.

## 8. Interview questions
1. What can jsdom not test?

## 9. Strong model answers
1. Layout and colour contrast; use a real browser for those.

## 10. Practical exercise
Write a Testcontainers test for the assignment eligibility rule.
