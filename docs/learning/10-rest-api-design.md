# 10 — REST API Design

## 1. What it means
Resource-oriented URLs, correct verbs and status codes, stable error shapes, pagination.

## 2. Why WorkFlowHub needs it
The frontend and future clients depend on a predictable contract.

## 3. Real feature where it is used
Task comments and paginated task lists.

## 4. Source files
- `task/controller/CommentController.java`
- `task/controller/TaskController.java`

## 5. Code from the project
```java
// task/controller/CommentController.java
    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(commentService.addComment(projectId, taskId, request));
```

```java
// task/controller/TaskController.java
    @GetMapping("/page")
    public ResponseEntity<PagedResponse<TaskResponse>> getTasksPage(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        return ResponseEntity.ok(
                taskService.getTasksPage(projectId, page, size)
        );
    }
```

## 6. How the code works internally
Nested resources (`/projects/{id}/tasks/{id}/comments`) express ownership; `201 Created` for creation; `204` for deletion; page size is capped server-side.

## 7. Common mistakes
- Verbs in URLs.
- Unbounded lists.
- Changing response shapes without versioning.

## 8. Interview questions
1. PUT versus PATCH?

## 9. Strong model answers
1. PUT replaces a resource; PATCH changes part of it. The task PATCH only updates fields that are present.

## 10. Practical exercise
Add `GET /api/projects/{id}/tasks/page?status=DONE` with a status filter.
