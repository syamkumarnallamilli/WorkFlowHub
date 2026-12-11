# 16 — TypeScript in Practice

## 1. What it means
Types that mirror the backend contract and make illegal states unrepresentable.

## 2. Why WorkFlowHub needs it
The original client types disagreed with the real API.

## 3. Real feature where it is used
DTO types and a typed error class.

## 4. Source files
- `src/lib/api/types.ts`
- `src/lib/api/error.ts`
- `src/features/tasks/api.ts`

## 5. Code from the project
```ts
// frontend/src/features/tasks/api.ts
export type TaskStatus =
  | "TODO"
  | "IN_PROGRESS"
  | "IN_REVIEW"
  | "DONE"
  | "CANCELLED";

export type TaskPriority = "LOW" | "MEDIUM" | "HIGH" | "URGENT";
```

```ts
// frontend/src/lib/api/error.ts
export class ApiError extends Error {
  readonly status: number;
  readonly code: string;
  readonly fieldErrors: FieldErrors;

  constructor(
    message: string,
    options: {
      status: number;
      code?: string;
      fieldErrors?: FieldErrors | null;
    },
  ) {
    super(message);

    this.name = "ApiError";
    this.status = options.status;
    this.code = options.code ?? "UNKNOWN_ERROR";
    this.fieldErrors = options.fieldErrors ?? {};
  }
```

## 6. How the code works internally
String-literal unions model enums; `ApiError` carries `status`, `code` and `fieldErrors`; generics (`apiClient<T>`) type responses.

## 7. Common mistakes
- `any`.
- Types that are guessed instead of derived from DTOs.
- Duplicating transition rules without a test.

## 8. Interview questions
1. Union type vs enum?

## 9. Strong model answers
1. A string-literal union has no runtime cost and matches JSON directly.

## 10. Practical exercise
Generate types from an OpenAPI document and diff with the hand-written ones.
