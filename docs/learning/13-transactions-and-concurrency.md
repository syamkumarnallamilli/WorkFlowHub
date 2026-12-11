# 13 — Transactions and Concurrency

## 1. What it means
Atomic units of work and optimistic locking.

## 2. Why WorkFlowHub needs it
Comment + notification must succeed or fail together; two editors must not silently overwrite each other.

## 3. Real feature where it is used
Adding a comment; changing task status with a version.

## 4. Source files
- `task/service/CommentServiceImpl.java`
- `task/service/TaskServiceImpl.java`
- `task/entity/Task.java`

## 5. Code from the project
```java
// task/service/TaskServiceImpl.java
    private void requireVersionMatches(
            Task task,
            Long expectedVersion) {

        if (expectedVersion != null
                && !expectedVersion.equals(task.getVersion())) {

            throw new BusinessException(
                    "TASK_VERSION_CONFLICT",
                    "The task was modified by another user. "
                            + "Please refresh and try again."
            );
```

## 6. How the code works internally
`@Transactional` on `addComment` wraps the comment insert and the notification inserts. `@Version` makes Hibernate reject stale writes inside one session; sending `version` from the client extends that protection across HTTP requests (409 on mismatch).

## 7. Common mistakes
- Believing `@Version` protects forms that never send the version.
- Catching exceptions inside a transaction and continuing.
- Long transactions around HTTP calls.

## 8. Interview questions
1. Optimistic vs pessimistic locking?

## 9. Strong model answers
1. Optimistic detects conflicts at write time using a version; pessimistic locks rows up front. Optimistic suits low-conflict edits like tasks.

## 10. Practical exercise
Write a test that sends two updates with the same version and expects the second to return 409.
