package com.onushiddhanto.controller;

import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RefreshTokenRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;
import com.onushiddhanto.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public authentication endpoints.
 *
 * <pre>
 * POST /api/auth/register  — create account (returns token pair)
 * POST /api/auth/login     — authenticate (returns token pair)
 * POST /api/auth/refresh   — exchange refresh token for new token pair
 * POST /api/auth/logout    — revoke refresh token
 * </pre>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new student account.
     *
     * <p>Example request:
     * <pre>{@code
     * POST /api/auth/register
     * {
     *   "name":        "রাশেদ রায়হান",
     *   "email":       "rashed@example.com",
     *   "password":    "Secret@123",
     *   "grade":       "Class 9",
     *   "institution": "Dhaka Residential Model College"
     * }
     * }</pre>
     *
     * <p>Example response (201 Created):
     * <pre>{@code
     * {
     *   "userId":       "3fa85f64-5717-4562-b3fc-2c963f66afa6",
     *   "accessToken":  "eyJhbGc...",
     *   "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
     *   "tokenType":    "Bearer",
     *   "expiresInMs":  900000,
     *   "name":         "রাশেদ রায়হান",
     *   "email":        "rashed@example.com",
     *   "role":         "STUDENT"
     * }
     * }</pre>
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * Authenticate with email and password.
     *
     * <p>Example request:
     * <pre>{@code
     * POST /api/auth/login
     * {
     *   "email":    "rashed@example.com",
     *   "password": "Secret@123"
     * }
     * }</pre>
     *
     * <p>Example response (200 OK): same shape as /register.
     * <br>On wrong credentials → 401. On account locked → 423.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Exchange a valid refresh token for a new access + refresh token pair (rotation).
     *
     * <p>Example request:
     * <pre>{@code
     * POST /api/auth/refresh
     * {
     *   "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
     * }
     * }</pre>
     *
     * <p>Example response (200 OK): same shape as /login.
     * <br>On invalid/expired token → 401.
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    /**
     * Revoke a refresh token (logout).
     *
     * <p>Example request:
     * <pre>{@code
     * POST /api/auth/logout
     * {
     *   "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
     * }
     * }</pre>
     *
     * <p>Response: 204 No Content.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
    }
}
