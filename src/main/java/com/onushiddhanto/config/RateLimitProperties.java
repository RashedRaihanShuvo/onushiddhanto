package com.onushiddhanto.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Per-endpoint rate-limit configuration bound from {@code app.ratelimit.*}.
 *
 * <ul>
 *   <li>{@code login}      — 10 requests/min per IP (brute-force protection)</li>
 *   <li>{@code submission} — 5 requests/min per authenticated user (contest fairness)</li>
 *   <li>{@code general}    — 100 requests/min per IP (general API protection)</li>
 * </ul>
 */
@ConfigurationProperties(prefix = "app.ratelimit")
public record RateLimitProperties(
        boolean enabled,
        EndpointLimit login,
        EndpointLimit submission,
        EndpointLimit general
) {
    /**
     * Token-bucket parameters for a single endpoint group.
     *
     * @param capacity      maximum tokens (burst size)
     * @param refillSeconds window in which all tokens refill
     */
    public record EndpointLimit(int capacity, int refillSeconds) {
    }
}
