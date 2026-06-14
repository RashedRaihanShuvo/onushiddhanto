package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RefreshTokenRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;

/**
 * Authentication use cases: register, login, token refresh, and logout.
 */
public interface AuthService {

    /**
     * Registers a new student account and returns access + refresh tokens.
     *
     * @throws com.onushiddhanto.exception.DuplicateResourceException if email already in use
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates credentials and returns access + refresh tokens.
     * Tracks failed attempts; locks account for 15 min after 5 consecutive failures.
     *
     * @throws org.springframework.security.authentication.LockedException        if account is locked
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials wrong
     */
    AuthResponse login(LoginRequest request);

    /**
     * Validates the given refresh token, revokes it, and issues a new token pair (rotation).
     *
     * @throws com.onushiddhanto.exception.TokenRefreshException if token is missing / expired / revoked
     */
    AuthResponse refresh(RefreshTokenRequest request);

    /**
     * Revokes the given refresh token so it can no longer be used.
     * Silently ignores unknown tokens.
     */
    void logout(String refreshToken);
}
