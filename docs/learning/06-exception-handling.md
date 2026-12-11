# 06 — Exception Handling

## 1. What it means
Turning failures into precise HTTP responses without leaking internals.

## 2. Why WorkFlowHub needs it
The original handler turned many client mistakes into HTTP 500.

## 3. Real feature where it is used
Global error mapping and typed business errors.

## 4. Source files
- `common/exception/GlobalExceptionHandler.java`
- `common/exception/BusinessException.java`
- `common/exception/ApiErrorResponse.java`

## 5. Code from the project
```java
// common/exception/GlobalExceptionHandler.java
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "DATA_INTEGRITY_VIOLATION",
                "The request conflicts with existing data"
        );
    }
```

```java
// common/exception/GlobalExceptionHandler.java
            case "INVALID_CREDENTIALS",
                 "INVALID_REFRESH_TOKEN_USER" ->
                    HttpStatus.UNAUTHORIZED;

            // Authenticated but not permitted
            case "ACCOUNT_DEACTIVATED",
                 "ACCOUNT_NOT_ACTIVE",
                 "ACCOUNT_SUSPENDED",
```

## 6. How the code works internally
A `@RestControllerAdvice` maps exception types to responses. `BusinessException` carries a stable `code`; a `switch` maps code → status. Database messages are never returned; the client receives a generic conflict message.

## 7. Common mistakes
- Catching `Exception` and returning 200.
- Returning stack traces or SQL messages.
- Using 400 for everything.

## 8. Interview questions
1. Why a stable error `code` besides the message?
2. Why 409 for `DataIntegrityViolationException`?

## 9. Strong model answers
1. Clients branch on codes (for example `EMAIL_NOT_VERIFIED`); messages are for humans and may change.
2. It means the request conflicts with existing state, typically a duplicate under concurrency.

## 10. Practical exercise
Add a code `PROJECT_ARCHIVED` and map it to 409; then show it in the frontend.
