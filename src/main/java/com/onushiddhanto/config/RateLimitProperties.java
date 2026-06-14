package com.onushiddhanto.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Rate-limit configuration bound from {@code app.ratelimit.*}.
 *
 * <p>Per the proposal, contest submissions are throttled (e.g. 1 request per
 * 5 seconds) so a bot/script cannot take the free server down.</p>
 *
 * @param capacity      maximum number of tokens (requests) in a bucket
 * @param refillSeconds number of seconds over which the bucket fully refills
 * @param enabled       master switch for the rate-limit filter
 */
@ConfigurationProperties(prefix = "app.ratelimit")
public record RateLimitProperties(
        int capacity,
        int refillSeconds,
        boolean enabled
) {
}
