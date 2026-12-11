# 12 — MySQL and SQL

## 1. What it means
Relational modelling, derived queries and pagination in SQL.

## 2. Why WorkFlowHub needs it
MySQL is the source of truth; paging must happen in the database.

## 3. Real feature where it is used
Paged task and notification lists.

## 4. Source files
- `task/repository/TaskRepository.java`
- `notification/repository/NotificationRepository.java`

## 5. Code from the project
```java
// task/repository/TaskRepository.java
    Page<Task> findAllByProjectIdAndOrganizationId(
            Long projectId,
            Long organizationId,
            Pageable pageable
    );
```

## 6. How the code works internally
Spring Data derives roughly `SELECT ... FROM tasks WHERE project_id=? AND organization_id=? ORDER BY id DESC LIMIT ?,?` plus a `COUNT(*)` query for `totalElements`. Sorting by `id` as a tie-breaker keeps pages stable.

## 7. Common mistakes
- OFFSET pagination on huge tables without an index.
- Sorting by a non-unique column only.
- Filtering tenants in Java instead of SQL.

## 8. Interview questions
1. Why include `organization_id` in the query even when the project id is given?

## 9. Strong model answers
1. Defence in depth: a wrong project id from another tenant still returns nothing.

## 10. Practical exercise
Write the SQL for "my tasks due this week" and add the index it needs.
