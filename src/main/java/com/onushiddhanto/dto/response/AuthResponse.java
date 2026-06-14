package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.Role;

import java.util.UUID;

/**
 * Returned on successful register, login, or token refresh.
 *
 * @param userId        the authenticated user's UUID
 * @param accessToken   short-lived JWT (15 min) — send in Authorization header
 * @param refreshToken  long-lived opaque token (7 days) — send to /api/auth/refresh
 * @param tokenType     always {@code "Bearer"}
 * @param expiresInMs   access token lifetime in milliseconds
 * @param name          user's display name
 * @param username      user's unique handle (used in profile URLs)
 * @param email         user's email
 * @param role          user's role (ADMIN / PROBLEM_SETTER / STUDENT)
 */
public record AuthResponse(
        UUID userId,
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        String name,
        String username,
        String email,
        Role role
) {
    public static AuthResponse of(UUID userId, String accessToken, String refreshToken,
                                   long expiresInMs, String name, String username,
                                   String email, Role role) {
        return new AuthResponse(userId, accessToken, refreshToken, "Bearer",
                expiresInMs, name, username, email, role);
    }
}
