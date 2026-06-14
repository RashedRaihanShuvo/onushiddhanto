package com.onushiddhanto.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT configuration bound from {@code app.jwt.*} properties.
 *
 * @param secret      Base64-encoded signing secret (must be at least 256 bits
 *                    for HS256). Injected from the {@code JWT_SECRET} env var.
 * @param expirationMs Access token lifetime in milliseconds.
 * @param issuer      Token issuer claim.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        long expirationMs,
        String issuer
) {
}
