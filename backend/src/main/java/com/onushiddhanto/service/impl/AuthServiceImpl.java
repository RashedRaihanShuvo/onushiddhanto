package com.onushiddhanto.service.impl;

import com.onushiddhanto.config.JwtProperties;
import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RefreshTokenRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;
import com.onushiddhanto.entity.RefreshToken;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.exception.DuplicateResourceException;
import com.onushiddhanto.exception.TokenRefreshException;
import com.onushiddhanto.repository.RefreshTokenRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.security.JwtService;
import com.onushiddhanto.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           JwtProperties jwtProperties,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase().trim();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("এই ইমেইল দিয়ে ইতিমধ্যে অ্যাকাউন্ট আছে");
        }

        String username = resolveUsername(request.username(), request.name());

        User user = User.builder()
                .name(request.name().trim())
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .grade(request.grade())
                .institution(request.institution())
                .overallRating(User.DEFAULT_RATING)
                .enabled(true)
                .build();

        userRepository.save(user);
        return buildTokenPair(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().toLowerCase().trim();

        User user = userRepository.findByEmail(email).orElse(null);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (LockedException e) {
            throw e;
        } catch (BadCredentialsException e) {
            if (user != null) {
                recordFailedAttempt(user);
            }
            throw e;
        }

        if (user == null) {
            user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("Authenticated user vanished: " + email));
        }
        resetLoginAttempts(user);

        return buildTokenPair(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new TokenRefreshException("রিফ্রেশ টোকেন পাওয়া যায়নি"));

        if (!stored.isValid()) {
            throw new TokenRefreshException("রিফ্রেশ টোকেনের মেয়াদ শেষ বা বাতিল হয়েছে। আবার লগইন করুন।");
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return buildTokenPair(stored.getUser());
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private String resolveUsername(String requestedUsername, String name) {
        if (requestedUsername != null && !requestedUsername.isBlank()) {
            String candidate = requestedUsername.trim();
            if (userRepository.existsByUsername(candidate)) {
                throw new DuplicateResourceException("এই ইউজারনেম ইতিমধ্যে ব্যবহার হচ্ছে");
            }
            return candidate;
        }
        return generateUniqueUsername(name);
    }

    private String generateUniqueUsername(String name) {
        // Produce a URL-safe base from the display name (ASCII only)
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9]", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");

        if (base.isEmpty()) base = "user";
        if (base.length() > 40) base = base.substring(0, 40);

        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }

    private AuthResponse buildTokenPair(User user) {
        String accessToken = jwtService.generateAccessToken(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(jwtProperties.refreshExpirationMs(), ChronoUnit.MILLIS))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.of(
                user.getId(),
                accessToken,
                refreshToken.getToken(),
                jwtProperties.expirationMs(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getRole());
    }

    private void recordFailedAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountLockedUntil(
                    Instant.now().plus(LOCK_DURATION_MINUTES, ChronoUnit.MINUTES));
            user.setFailedLoginAttempts(0);
        } else {
            user.setFailedLoginAttempts(attempts);
        }
        userRepository.save(user);
    }

    private void resetLoginAttempts(User user) {
        if (user.getFailedLoginAttempts() != 0 || user.getAccountLockedUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            userRepository.save(user);
        }
    }
}
