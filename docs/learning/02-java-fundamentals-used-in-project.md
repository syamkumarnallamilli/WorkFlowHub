# 02 — Java Fundamentals Used in the Project

## 1. What it means
Records, enums, generics, Optional and switch expressions as used in WorkFlowHub.

## 2. Why WorkFlowHub needs it
DTOs should be immutable and concise; states such as task status must be a closed set.

## 3. Real feature where it is used
Request/response DTOs, task statuses, error-to-HTTP mapping.

## 4. Source files
- `task/dto/CommentRequest.java`
- `task/entity/TaskStatus.java`
- `common/response/PagedResponse.java`
- `common/exception/GlobalExceptionHandler.java`

## 5. Code from the project
```java
// task/dto/CommentRequest.java
public record CommentRequest(

        @NotBlank(message = "Comment cannot be empty")
        @Size(
                max = 5000,
                message = "Comment must not exceed 5000 characters"
        )
        String content
```

```java
// common/response/PagedResponse.java
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
```

## 6. How the code works internally
A record generates the constructor, accessors, `equals` and `hashCode`; Bean Validation annotations on components validate JSON bodies. `PagedResponse<T>` is generic so one envelope serves tasks, comments and notifications.

## 7. Common mistakes
- Using mutable classes for DTOs.
- Comparing enums with `equals` on strings.
- Exposing JPA entities directly instead of records.

## 8. Interview questions
1. Why use a record for a DTO?
2. What does the generic parameter in `PagedResponse<T>` buy you?

## 9. Strong model answers
1. It is an immutable data carrier with no boilerplate; its fields are exactly the contract.
2. Type safety: the same pagination envelope can wrap any element type without casts.

## 10. Practical exercise
Add a `CommentCountResponse` record and return it from a new endpoint.
