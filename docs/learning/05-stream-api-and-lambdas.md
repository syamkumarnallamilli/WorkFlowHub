# 05 — Stream API and Lambdas

## 1. What it means
Functional-style transformation of collections and Optionals.

## 2. Why WorkFlowHub needs it
Mapping entities to DTOs and chaining Optional checks are everywhere in the service layer.

## 3. Real feature where it is used
Password reset lookup chain; page mapping.

## 4. Source files
- `auth/service/PasswordResetService.java`
- `task/service/CommentServiceImpl.java`

## 5. Code from the project
```java
// auth/service/PasswordResetService.java
    private final UserRepository userRepository;
    private final VerificationTokenService verificationTokenService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;

    public PasswordResetService(
            UserRepository userRepository,
            VerificationTokenService verificationTokenService,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            EmailService emailService
```

```java
// task/service/CommentServiceImpl.java
        return PagedResponse.from(
                commentRepository
                        .findAllByTaskId(taskId, pageable)
                        .map(this::toResponse)
        );
```

## 6. How the code works internally
`Optional.filter(...).ifPresent(...)` expresses "only if verified and active, then send the code" without nested ifs. `Page.map(this::toResponse)` converts each entity lazily into a DTO while preserving paging metadata.

## 7. Common mistakes
- Calling `Optional.get()` without checking.
- Side effects inside `map`.
- Streams over huge collections that should have been paginated in SQL.

## 8. Interview questions
1. Why does `requestReset` return normally for unknown emails?

## 9. Strong model answers
1. The Optional chain simply does nothing, so the response is identical and accounts cannot be enumerated.

## 10. Practical exercise
Rewrite `notifyInterestedPeople` using streams and compare readability.
