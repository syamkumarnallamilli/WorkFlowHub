package com.workflowhub.backend.common.exception;

import com.workflowhub.backend.common.response.ApiErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        new ApiErrorResponse(
                                "RESOURCE_NOT_FOUND",
                                exception.getMessage(),
                                null
                        )
                );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(
            BusinessException exception
    ) {

        HttpStatus status =
                resolveBusinessExceptionStatus(
                        exception.getCode()
                );

        return ResponseEntity
                .status(status)
                .body(
                        new ApiErrorResponse(
                                exception.getCode(),
                                exception.getMessage(),
                                null
                        )
                );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(
                        new ApiErrorResponse(
                                "FORBIDDEN",
                                exception.getMessage(),
                                null
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception
    ) {

        Map<String, String> fieldErrors =
                new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        fieldErrors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        new ApiErrorResponse(
                                "VALIDATION_ERROR",
                                "Request validation failed",
                                fieldErrors
                        )
                );
    }
@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
public ResponseEntity<ApiErrorResponse> handleOptimisticLockingFailure(
        ObjectOptimisticLockingFailureException exception
) {

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                    new ApiErrorResponse(
                            "OPTIMISTIC_LOCK_CONFLICT",
                            "The task was modified by another user. Please refresh and try again.",
                            null
                    )
            );
}
    // =========================================================
    // CLIENT ERRORS THAT PREVIOUSLY FELL THROUGH TO HTTP 500
    // =========================================================

    /**
     * Services throw IllegalArgumentException with first-party,
     * user-safe messages (for example "Task title cannot be empty").
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "BAD_REQUEST",
                exception.getMessage()
        );
    }

    /** Malformed JSON, unknown enum value, wrong field type, empty body. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(
            HttpMessageNotReadableException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "MALFORMED_REQUEST",
                "Request body is missing or malformed"
        );
    }

    /** Non-numeric path/query values such as /projects/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "INVALID_PARAMETER",
                "Invalid value for parameter '"
                        + exception.getName() + "'"
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "MISSING_PARAMETER",
                "Required parameter '"
                        + exception.getParameterName() + "' is missing"
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Request validation failed"
        );
    }

    /**
     * Unique/foreign-key violations that slip past service-level checks,
     * for example two simultaneous requests creating the same relationship.
     * The database message is never returned to the client.
     */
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

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception
    ) {
        return error(
                HttpStatus.METHOD_NOT_ALLOWED,
                "METHOD_NOT_ALLOWED",
                "HTTP method is not supported for this endpoint"
        );
    }

    /** Unknown route. Spring 6.1+ throws this instead of returning 404. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResource(
            NoResourceFoundException exception
    ) {
        return error(
                HttpStatus.NOT_FOUND,
                "ROUTE_NOT_FOUND",
                "The requested resource was not found"
        );
    }

    private ResponseEntity<ApiErrorResponse> error(
            HttpStatus status,
            String code,
            String message
    ) {
        return ResponseEntity
                .status(status)
                .body(new ApiErrorResponse(code, message, null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
            Exception exception
    ) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new ApiErrorResponse(
                                "INTERNAL_SERVER_ERROR",
                                "An unexpected error occurred",
                                null
                        )
                );
    }

    private HttpStatus resolveBusinessExceptionStatus(
            String code
    ) {

        return switch (code) {

            // Authentication / session errors
            case "INVALID_REFRESH_TOKEN",
                 "REFRESH_TOKEN_EXPIRED" ->
                    HttpStatus.UNAUTHORIZED;

            // Validation / business-rule errors
            case "INVALID_OTP",
                 "OTP_EXPIRED",
                 "OTP_ATTEMPTS_EXCEEDED",
                 "EMAIL_ALREADY_VERIFIED",
                 "EMAIL_NOT_VERIFIED" ->
                    HttpStatus.BAD_REQUEST;

            // Duplicate / conflict errors
            case "EMAIL_ALREADY_EXISTS",
                 "ORGANIZATION_SLUG_ALREADY_EXISTS",
                 "MEMBERSHIP_ALREADY_EXISTS" ->
                        HttpStatus.CONFLICT;
                    


                        case "INVALID_ORGANIZATION_ROLE" ->
        HttpStatus.BAD_REQUEST;

case "LAST_ORGANIZATION_ADMIN" ->
                        HttpStatus.CONFLICT;
        


                        case "INVITATION_ALREADY_EXISTS",
     "USER_ALREADY_ORGANIZATION_MEMBER" ->
        HttpStatus.CONFLICT;

case "INVALID_INVITATION_TOKEN",
     "INVITATION_NOT_PENDING",
     "INVITATION_EXPIRED",
     "INVALID_INVITATION_ROLE",
     "ORGANIZATION_NOT_ACTIVE" ->
        HttpStatus.BAD_REQUEST;
case "TEAM_NAME_ALREADY_EXISTS",
     "TEAM_KEY_ALREADY_EXISTS",
                                "TEAM_MEMBER_ALREADY_EXISTS" ->
                        HttpStatus.CONFLICT;
     
            // Authentication failures
            case "INVALID_CREDENTIALS",
                 "INVALID_REFRESH_TOKEN_USER" ->
                    HttpStatus.UNAUTHORIZED;

            // Authenticated but not permitted
            case "ACCOUNT_DEACTIVATED",
                 "ACCOUNT_NOT_ACTIVE",
                 "ACCOUNT_SUSPENDED",
                 "ORGANIZATION_ACCESS_DENIED",
                 "ORGANIZATION_MEMBERSHIP_INACTIVE",
                 "ORGANIZATION_CONTEXT_REQUIRED" ->
                    HttpStatus.FORBIDDEN;

            case "USER_NOT_FOUND" ->
                    HttpStatus.NOT_FOUND;

            // Duplicate / stale-write conflicts
            case "USERNAME_ALREADY_EXISTS",
                 "PROJECT_MEMBER_ALREADY_EXISTS",
                 "PROJECT_TEAM_ALREADY_EXISTS",
                 "TEAM_MEMBER_ALREADY_REMOVED",
                 "TASK_VERSION_CONFLICT",
                 "INVALID_TASK_STATUS_TRANSITION" ->
                    HttpStatus.CONFLICT;

            // Other business exceptions
            default ->
                    HttpStatus.BAD_REQUEST;
        };
    }
}