package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.Role;

/**
 * Returned on successful registration or login.
 *
 * @param token       the signed JWT access token
 * @param tokenType   token scheme, always {@code "Bearer"}
 * @param expiresInMs token lifetime in milliseconds
 * @param name        the user's display name
 * @param email       the user's email
 * @param role        the user's role
 */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        String name,
        String email,
        Role role
) {
    public static AuthResponse of(String token, long expiresInMs,
                                  String name, String email, Role role) {
        return new AuthResponse(token, "Bearer", expiresInMs, name, email, role);
    }
}
