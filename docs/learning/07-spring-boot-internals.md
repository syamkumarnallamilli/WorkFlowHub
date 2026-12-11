# 07 — Spring Boot Internals

## 1. What it means
Auto-configuration, property binding and the application context.

## 2. Why WorkFlowHub needs it
Security, JPA and web behaviour come from starters; understanding them is essential for debugging.

## 3. Real feature where it is used
Configuration from environment variables; injecting the cookie flag.

## 4. Source files
- `application.properties`
- `auth/controller/AuthController.java`
- `config/CorsConfig.java`

## 5. Code from the project
```java
// auth/controller/AuthController.java
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            SecurityContextService securityContextService,
            @org.springframework.beans.factory.annotation.Value(
                    "${app.cookie.secure:false}"
            ) boolean cookieSecure
    ) {
        this.authService = authService;
        this.securityContextService = securityContextService;
        this.cookieSecure = cookieSecure;
    }
```

```java
// config/CorsConfig.java
    public CorsConfigurationSource corsConfigurationSource(
            @org.springframework.beans.factory.annotation.Value(
                    "${app.cors.allowed-origins:http://localhost:3000}"
            ) List<String> allowedOrigins
    ) {

        CorsConfiguration configuration =
                new CorsConfiguration();
```

## 6. How the code works internally
`@Value("${app.cookie.secure:false}")` binds a property (itself fed by `COOKIE_SECURE`) into a constructor argument. Spring converts the comma-separated origins string into a `List<String>`.

## 7. Common mistakes
- Reading environment variables manually.
- Putting secrets in `application.properties`.

## 8. Interview questions
1. How does Spring turn `COOKIE_SECURE=true` into a boolean?

## 9. Strong model answers
1. The placeholder resolves to the string `true` and the conversion service converts it to the constructor parameter type.

## 10. Practical exercise
Add a `@ConfigurationProperties` class for the three `app.*` settings.
