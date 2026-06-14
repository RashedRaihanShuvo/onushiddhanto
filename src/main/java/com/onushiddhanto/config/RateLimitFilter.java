package com.onushiddhanto.config;

import com.onushiddhanto.security.JwtService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-endpoint rate limiting backed by Bucket4j. Active only when
 * {@code app.ratelimit.enabled=true}.
 *
 * <ul>
 *   <li>POST /api/auth/login  — 10 req/min per IP (brute-force protection)</li>
 *   <li>POST /api/submissions — 5 req/min per authenticated user (contest fairness)</li>
 *   <li>Everything else under /api/ — 100 req/min per IP</li>
 * </ul>
 */
@Component
@ConditionalOnProperty(prefix = "app.ratelimit", name = "enabled", havingValue = "true")
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH      = "/api/auth/login";
    private static final String SUBMISSION_PATH = "/api/submissions";
    private static final String BEARER_PREFIX   = "Bearer ";

    private final RateLimitProperties properties;
    private final JwtService jwtService;

    private final Map<String, Bucket> loginBuckets      = new ConcurrentHashMap<>();
    private final Map<String, Bucket> submissionBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> generalBuckets    = new ConcurrentHashMap<>();

    public RateLimitFilter(RateLimitProperties properties, JwtService jwtService) {
        this.properties = properties;
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        // Only throttle /api/** traffic; health/static endpoints are exempt.
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String uri    = request.getRequestURI();
        String method = request.getMethod();
        String ip     = resolveClientIp(request);

        Bucket bucket;

        if ("POST".equals(method) && LOGIN_PATH.equals(uri)) {
            // Login: rate-limit per IP to block credential stuffing
            bucket = loginBuckets.computeIfAbsent(ip, k -> newBucket(properties.login()));

        } else if ("POST".equals(method) && uri.startsWith(SUBMISSION_PATH)) {
            // Submission: rate-limit per authenticated user (fall back to IP if no token)
            String userId = extractUserId(request);
            String key    = userId != null ? "user:" + userId : "ip:" + ip;
            bucket = submissionBuckets.computeIfAbsent(key, k -> newBucket(properties.submission()));

        } else {
            // General: rate-limit per IP
            bucket = generalBuckets.computeIfAbsent(ip, k -> newBucket(properties.general()));
        }

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            sendTooManyRequests(response, uri);
        }
    }

    private Bucket newBucket(RateLimitProperties.EndpointLimit limit) {
        Bandwidth bandwidth = Bandwidth.builder()
                .capacity(limit.capacity())
                .refillGreedy(limit.capacity(), Duration.ofSeconds(limit.refillSeconds()))
                .build();
        return Bucket.builder().addLimit(bandwidth).build();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Nullable
    private String extractUserId(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        try {
            return jwtService.extractUserId(header.substring(BEARER_PREFIX.length()));
        } catch (Exception e) {
            return null;
        }
    }

    private void sendTooManyRequests(HttpServletResponse response, String path)
            throws IOException {
        response.setStatus(429);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"timestamp\":\"%s\",\"status\":429,\"error\":\"Too Many Requests\","
                        .formatted(Instant.now()) +
                "\"message\":\"অনেক বেশি রিকোয়েস্ট। একটু পরে আবার চেষ্টা করুন।\"," +
                "\"path\":\"%s\"}".formatted(path));
    }
}
