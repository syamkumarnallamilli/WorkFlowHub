# 08 — Dependency Injection and IoC

## 1. What it means
The container creates and wires objects; classes declare what they need.

## 2. Why WorkFlowHub needs it
Services depend on repositories and other services; hand-wiring would be brittle.

## 3. Real feature where it is used
The new password-reset service and notification service.

## 4. Source files
- `auth/service/PasswordResetService.java`
- `notification/service/NotificationServiceImpl.java`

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
    ) {
        this.userRepository = userRepository;
        this.verificationTokenService = verificationTokenService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.emailService = emailService;
    }
```

## 6. How the code works internally
A single constructor makes Spring inject all dependencies. Fields are `final`, so a service cannot exist half-built. Beans are singletons by default, so they must be stateless.

## 7. Common mistakes
- Field injection with `@Autowired` (hides dependencies, hinders tests).
- Storing per-request state in a singleton service.
- Circular dependencies between services.

## 8. Interview questions
1. Why avoid circular dependencies?

## 9. Strong model answers
1. They hide design problems and can fail at startup; `CommentService → TaskService → NotificationService` is acyclic by design.

## 10. Practical exercise
Write a Mockito test for `PasswordResetService.requestReset` with mocked collaborators.
