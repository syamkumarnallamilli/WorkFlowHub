/**
 * Wire contract of the WorkFlowHub backend (Spring Boot).
 *
 * Successful responses are the DTO itself (no { success, data } envelope).
 * Errors are produced by GlobalExceptionHandler as ApiErrorResponse.
 * Verified against controllers/DTOs in backend source (see docs/00-existing-project-audit.md).
 */
export interface ApiErrorResponse {
  success: false;
  code: string;
  message: string;
  /** field name -> message. null when the error is not a validation error. */
  fieldErrors: Record<string, string> | null;
  timestamp: string;
}

export type FieldErrors = Record<string, string>;
