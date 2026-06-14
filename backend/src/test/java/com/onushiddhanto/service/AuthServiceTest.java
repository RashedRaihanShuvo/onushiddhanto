package com.onushiddhanto.service;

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
import com.onushiddhanto.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private JwtProperties jwtProperties;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private static final String TEST_EMAIL = "student@test.com";
    private static final String TEST_PASSWORD = "secret123";
    private static final String TEST_NAME = "Test Student";

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .name(TEST_NAME)
                .username("test_student")
                .email(TEST_EMAIL)
                .passwordHash("$2a$12$hashedpassword")
                .role(Role.STUDENT)
                .overallRating(1200)
                .enabled(true)
                .build();
        // Simulate JPA-assigned ID
        testUser.setId(UUID.randomUUID());
    }

    // ── register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register_success → user সংরক্ষিত হয়, BCrypt encode হয়, token pair return করে")
    void register_success() {
        RegisterRequest request = new RegisterRequest(TEST_NAME, "test_student",
                TEST_EMAIL, TEST_PASSWORD, "Class 9", null);

        when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(false);
        when(userRepository.existsByUsername("test_student")).thenReturn(false);
        when(passwordEncoder.encode(TEST_PASSWORD)).thenReturn("$2a$12$encoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access.token.value");
        when(jwtProperties.refreshExpirationMs()).thenReturn(3_600_000L);
        when(jwtProperties.expirationMs()).thenReturn(900_000L);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AuthResponse result = authService.register(request);

        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("access.token.value");
        assertThat(result.refreshToken()).isNotNull();
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.role()).isEqualTo(Role.STUDENT);

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode(TEST_PASSWORD);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("register_duplicateEmail → DuplicateResourceException throw করে")
    void register_duplicateEmail_throwsDuplicateResourceException() {
        RegisterRequest request = new RegisterRequest(TEST_NAME, null,
                TEST_EMAIL, TEST_PASSWORD, null, null);

        when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("ইমেইল");

        verify(userRepository, never()).save(any());
    }

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login_success → সঠিক credentials-এ token pair return করে")
    void login_success() {
        LoginRequest request = new LoginRequest(TEST_EMAIL, TEST_PASSWORD);

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));
        // authenticate() returns Authentication — null return from unmocked call is fine here
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access.token.value");
        when(jwtProperties.refreshExpirationMs()).thenReturn(3_600_000L);
        when(jwtProperties.expirationMs()).thenReturn(900_000L);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AuthResponse result = authService.login(request);

        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("access.token.value");
        assertThat(result.email()).isEqualTo(TEST_EMAIL);
    }

    @Test
    @DisplayName("login_wrongPassword → BadCredentialsException throw করে, failed attempt record হয়")
    void login_wrongPassword_throwsBadCredentialsException() {
        LoginRequest request = new LoginRequest(TEST_EMAIL, "wrong_password");

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        // recordFailedAttempt should have been called → save should be invoked
        verify(userRepository).save(testUser);
        assertThat(testUser.getFailedLoginAttempts()).isEqualTo(1);
    }

    @Test
    @DisplayName("login_accountLocked → 5 বার ব্যর্থ হওয়ার পর LockedException throw করে")
    void login_accountLocked_throwsLockedException() {
        LoginRequest request = new LoginRequest(TEST_EMAIL, "wrong");

        // Account is already locked in Spring Security layer
        doThrow(new LockedException("Account locked"))
                .when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(LockedException.class);
    }

    @Test
    @DisplayName("login_failedAttempts → 5তম ব্যর্থতায় account lock হয় এবং counter reset হয়")
    void login_fifthFailure_locksAccount() {
        LoginRequest request = new LoginRequest(TEST_EMAIL, "wrong");
        testUser.setFailedLoginAttempts(4); // already 4 failures

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager).authenticate(any());
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        // After 5th failure → accountLockedUntil set, counter reset to 0
        assertThat(testUser.getAccountLockedUntil()).isNotNull();
        assertThat(testUser.getAccountLockedUntil()).isAfter(Instant.now());
        assertThat(testUser.getFailedLoginAttempts()).isEqualTo(0);
    }

    // ── refresh ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("refreshToken_success → valid token-এ নতুন access token return করে, পুরানো token revoke হয়")
    void refreshToken_success() {
        String tokenValue = UUID.randomUUID().toString();
        RefreshToken stored = RefreshToken.builder()
                .token(tokenValue)
                .user(testUser)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .revoked(false)
                .build();

        RefreshTokenRequest request = new RefreshTokenRequest(tokenValue);

        when(refreshTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(stored));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateAccessToken(testUser)).thenReturn("new.access.token");
        when(jwtProperties.refreshExpirationMs()).thenReturn(3_600_000L);
        when(jwtProperties.expirationMs()).thenReturn(900_000L);

        AuthResponse result = authService.refresh(request);

        assertThat(result.accessToken()).isEqualTo("new.access.token");
        // Old token should be revoked
        assertThat(stored.isRevoked()).isTrue();
        // Two saves: one to revoke old token, one to save new refresh token
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("refreshToken_expired → expired token-এ TokenRefreshException throw করে")
    void refreshToken_expired_throwsTokenRefreshException() {
        String tokenValue = UUID.randomUUID().toString();
        RefreshToken expiredToken = RefreshToken.builder()
                .token(tokenValue)
                .user(testUser)
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS)) // already expired
                .revoked(false)
                .build();

        RefreshTokenRequest request = new RefreshTokenRequest(tokenValue);
        when(refreshTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(expiredToken));

        assertThatThrownBy(() -> authService.refresh(request))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    @DisplayName("refreshToken_revoked → revoked token-এ TokenRefreshException throw করে")
    void refreshToken_revoked_throwsTokenRefreshException() {
        String tokenValue = UUID.randomUUID().toString();
        RefreshToken revokedToken = RefreshToken.builder()
                .token(tokenValue)
                .user(testUser)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .revoked(true)  // already revoked
                .build();

        RefreshTokenRequest request = new RefreshTokenRequest(tokenValue);
        when(refreshTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(revokedToken));

        assertThatThrownBy(() -> authService.refresh(request))
                .isInstanceOf(TokenRefreshException.class);
    }
}
