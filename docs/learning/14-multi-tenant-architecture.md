# 14 — Multi-tenant Architecture

## 1. What it means
Several customers share one deployment while their data stays isolated.

## 2. Why WorkFlowHub needs it
A leak between organizations would end the product.

## 3. Real feature where it is used
Every organization-scoped endpoint; comments reuse the task access gate.

## 4. Source files
- `task/service/CommentServiceImpl.java`
- `auth/security/OrganizationAuthorizationService.java`

## 5. Code from the project
```java
// task/service/CommentServiceImpl.java
    private Task requireTaskAccess(Long projectId, Long taskId) {

        // Throws 404/403 if the task is not visible to this person.
        taskService.getTask(projectId, taskId);

        return taskRepository
                .findByIdAndOrganizationId(
                        taskId,
                        securityContextService.getCurrentOrganizationId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found")
                );
    }

    private Comment requireComment(Long taskId, Long commentId) {
```

## 6. How the code works internally
The organization comes from the token. `getTask` verifies tenant and project membership; the entity is then loaded with `findByIdAndOrganizationId`. Resources of other tenants respond 404 so existence is not revealed.

## 7. Common mistakes
- Trusting an organization id sent by the client.
- Forgetting the tenant filter on a new repository method.
- Caching without a tenant key.

## 8. Interview questions
1. Shared schema vs schema-per-tenant?

## 9. Strong model answers
1. Shared schema is simpler and cheaper; it needs rigorous filtering and tests. Schema-per-tenant isolates more but costs operationally.

## 10. Practical exercise
Write an integration test that logs in to org A and requests a task of org B; expect 404.
