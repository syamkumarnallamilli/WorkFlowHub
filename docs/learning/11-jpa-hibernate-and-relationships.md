# 11 — JPA, Hibernate and Relationships

## 1. What it means
Mapping objects to tables, relationships, constraints and lazy loading.

## 2. Why WorkFlowHub needs it
Membership relationships are the core of tenancy and permissions.

## 3. Real feature where it is used
ProjectMember, ProjectTeam, Comment, Task.

## 4. Source files
- `project/entity/ProjectMember.java`
- `project/entity/ProjectTeam.java`
- `task/entity/Comment.java`

## 5. Code from the project
```java
// project/entity/ProjectMember.java
@Table(
        name = "project_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_members_project_user",
                        columnNames = {
                                "project_id",
                                "user_id"
```

## 6. How the code works internally
A unique constraint on `(project_id, user_id)` guarantees one membership regardless of application races. `@ManyToOne(fetch = LAZY)` avoids loading users until needed, which is why service methods that read them are `@Transactional`.

## 7. Common mistakes
- Relying on service checks without database constraints.
- EAGER fetching everywhere (N+1).
- Exposing entities in JSON.

## 8. Interview questions
1. Why both a service check and a unique constraint?

## 9. Strong model answers
1. The service gives a friendly error; the constraint is the final guarantee under concurrency.

## 10. Practical exercise
Export the generated DDL and confirm the unique keys exist.
