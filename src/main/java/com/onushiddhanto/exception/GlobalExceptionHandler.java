package com.onushiddhanto.exception;

import com.onushiddhanto.dto.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Translates exceptions into a uniform {@link ApiErrorResponse} JSON body
 * with Bangla messages.
 *
 * <p>HTTP status mapping:
 * <ul>
 *   <li>400 — validation errors (field-level messages)</li>
 *   <li>401 — bad credentials / expired token / invalid refresh token</li>
 *   <li>403 — authenticated but not authorised (wrong role)</li>
 *   <li>404 — resource not found</li>
 *   <li>409 — duplicate resource (e.g. email already in use)</li>
 *   <li>423 — account temporarily locked after repeated failures</li>
 *   <li>429 — too many requests (handled directly by RateLimitFilter)</li>
 *   <li>500 — unexpected server error</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter LOCK_FMT = DateTimeFormatter
            .ofPattern("HH:mm:ss")
            .withZone(ZoneId.of("Asia/Dhaka"));

    // ── 400 Validation ────────────────────────────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        ApiErrorResponse body = ApiErrorResponse.of(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "ইনপুট তথ্য সঠিক নয়",
                request.getRequestURI(),
                fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    // ── 401 Unauthorised ──────────────────────────────────────────────────────

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "ইমেইল বা পাসওয়ার্ড সঠিক নয়", request);
    }

    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<ApiErrorResponse> handleTokenRefresh(
            TokenRefreshException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(
            AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "প্রমাণীকরণ ব্যর্থ হয়েছে", request);
    }

    // ── 403 Forbidden ─────────────────────────────────────────────────────────

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN,
                "এই কাজটি করার অনুমতি আপনার নেই", request);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorResponse> handleDisabled(
            DisabledException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN,
                "আপনার অ্যাকাউন্ট নিষ্ক্রিয় করা হয়েছে। সাহায্যের জন্য যোগাযোগ করুন।", request);
    }

    // ── 400 Invalid Problem State ─────────────────────────────────────────────

    @ExceptionHandler(InvalidProblemStateException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidProblemState(
            InvalidProblemStateException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ── 409 Contest Not Live ──────────────────────────────────────────────────

    @ExceptionHandler(ContestNotLiveException.class)
    public ResponseEntity<ApiErrorResponse> handleContestNotLive(
            ContestNotLiveException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // ── 409 Contest State ─────────────────────────────────────────────────────

    @ExceptionHandler(ContestStateException.class)
    public ResponseEntity<ApiErrorResponse> handleContestState(
            ContestStateException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // ── 404 Not Found ─────────────────────────────────────────────────────────

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // ── 409 Conflict ──────────────────────────────────────────────────────────

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicate(
            DuplicateResourceException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // ── 423 Locked ────────────────────────────────────────────────────────────

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiErrorResponse> handleLocked(
            LockedException ex, HttpServletRequest request) {
        return build(HttpStatus.LOCKED,
                "অনেকবার ভুল পাসওয়ার্ড দেওয়ায় অ্যাকাউন্ট সাময়িকভাবে লক হয়েছে। " +
                        "১৫ মিনিট পরে আবার চেষ্টা করুন।",
                request);
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountLocked(
            AccountLockedException ex, HttpServletRequest request) {
        String until = ex.getLockedUntil() != null
                ? " " + LOCK_FMT.format(ex.getLockedUntil()) + " পর্যন্ত"
                : "";
        return build(HttpStatus.LOCKED,
                "অ্যাকাউন্ট সাময়িকভাবে লক হয়েছে।" + until + " আবার চেষ্টা করুন।",
                request);
    }

    // ── 500 Internal Server Error ─────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "একটি অপ্রত্যাশিত সমস্যা হয়েছে। আবার চেষ্টা করুন।", request);
    }

    // ── helper ────────────────────────────────────────────────────────────────

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status, String message, HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorResponse.of(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
