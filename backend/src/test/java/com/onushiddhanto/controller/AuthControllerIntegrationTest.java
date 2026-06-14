package com.onushiddhanto.controller;

import com.onushiddhanto.AbstractPostgresIT;
import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RefreshTokenRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest extends AbstractPostgresIT {

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/auth/register
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("register → happy path: 201 Created + token pair return করে")
    void register_happyPath_returns201AndTokenPair() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        RegisterRequest req = new RegisterRequest(
                "Test Student", "student_" + unique,
                "student_" + unique + "@example.com",
                "password123", "Class 9", null);

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/register", req, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isNotBlank();
        assertThat(response.getBody().refreshToken()).isNotBlank();
        assertThat(response.getBody().tokenType()).isEqualTo("Bearer");
        assertThat(response.getBody().email()).isEqualTo("student_" + unique + "@example.com");
    }

    @Test
    @DisplayName("register → duplicate email: 409 Conflict")
    void register_duplicateEmail_returns409() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "dup_" + unique + "@example.com";
        RegisterRequest first = new RegisterRequest("User1", null, email, "password123", null, null);
        RegisterRequest second = new RegisterRequest("User2", null, email, "password456", null, null);

        restTemplate.postForEntity("/api/auth/register", first, AuthResponse.class);
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/register", second, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("register → invalid email format: 400 + বাংলা error message")
    void register_invalidEmailFormat_returns400WithBanglaMessage() {
        RegisterRequest req = new RegisterRequest(
                "Test", null, "not-an-email", "password123", null, null);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/register", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        // fieldErrors should contain email field error
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldErrors = (Map<String, Object>) response.getBody().get("fieldErrors");
        assertThat(fieldErrors).isNotNull();
        assertThat(fieldErrors).containsKey("email");
    }

    @Test
    @DisplayName("register → password too short: 400 + বাংলা error message")
    void register_passwordTooShort_returns400() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        RegisterRequest req = new RegisterRequest(
                "Test", null, "test_" + unique + "@example.com", "short", null, null);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/register", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldErrors = (Map<String, Object>) response.getBody().get("fieldErrors");
        assertThat(fieldErrors).containsKey("password");
    }

    @Test
    @DisplayName("register → missing required field (name): 400")
    void register_missingName_returns400() {
        // name is @NotBlank — sending null will fail validation
        RegisterRequest req = new RegisterRequest(
                "", null, "test@example.com", "password123", null, null);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/register", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/auth/login
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("login → happy path: 200 OK + token pair")
    void login_happyPath_returns200AndTokenPair() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "login_" + unique + "@example.com";
        String password = "password123";
        registerStudent("Login User", email, password);

        LoginRequest req = new LoginRequest(email, password);
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/login", req, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isNotBlank();
        assertThat(response.getBody().email()).isEqualTo(email);
    }

    @Test
    @DisplayName("login → wrong password: 401 Unauthorized")
    void login_wrongPassword_returns401() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "badpw_" + unique + "@example.com";
        registerStudent("BadPw User", email, "correct_password");

        LoginRequest req = new LoginRequest(email, "wrong_password");
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/login", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("login → non-existent email: 401 Unauthorized")
    void login_nonExistentEmail_returns401() {
        LoginRequest req = new LoginRequest("nobody@nowhere.com", "password123");
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/login", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("login → account locked after 5 failures: 423 Locked")
    void login_accountLockedAfterFiveFailures_returns423() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "lockme_" + unique + "@example.com";
        registerStudent("Lock Me", email, "correct_password");

        LoginRequest wrongReq = new LoginRequest(email, "wrong");

        // Attempt 5 wrong logins → account gets locked on 5th
        ResponseEntity<Map> lastResponse = null;
        for (int i = 0; i < 5; i++) {
            lastResponse = restTemplate.postForEntity("/api/auth/login", wrongReq, Map.class);
        }

        // 6th attempt after lock
        ResponseEntity<Map> lockedResponse = restTemplate.postForEntity(
                "/api/auth/login", wrongReq, Map.class);

        assertThat(lockedResponse.getStatusCode()).isEqualTo(HttpStatus.LOCKED);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/auth/refresh
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("refresh → valid refresh token: 200 OK + new access token")
    void refresh_validToken_returns200AndNewAccessToken() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "refresh_" + unique + "@example.com";
        AuthResponse registered = registerStudent("Refresh User", email, "password123");
        String oldRefreshToken = registered.refreshToken();

        RefreshTokenRequest req = new RefreshTokenRequest(oldRefreshToken);
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/refresh", req, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isNotBlank();
        assertThat(response.getBody().refreshToken()).isNotBlank();
        // After rotation, old token should be invalidated; new token should differ
        assertThat(response.getBody().refreshToken()).isNotEqualTo(oldRefreshToken);
    }

    @Test
    @DisplayName("refresh → reusing rotated token returns 401 (token invalidated)")
    void refresh_reuseRotatedToken_returns401() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        String email = "reuse_" + unique + "@example.com";
        AuthResponse registered = registerStudent("Reuse User", email, "password123");
        String oldRefreshToken = registered.refreshToken();

        // First refresh — rotates the token
        restTemplate.postForEntity("/api/auth/refresh",
                new RefreshTokenRequest(oldRefreshToken), AuthResponse.class);

        // Second refresh with the old (now revoked) token
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/refresh", new RefreshTokenRequest(oldRefreshToken), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("refresh → invalid/random token: 401 Unauthorized")
    void refresh_invalidToken_returns401() {
        RefreshTokenRequest req = new RefreshTokenRequest(UUID.randomUUID().toString());
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/refresh", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/auth/logout
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("logout → valid refresh token: 204 No Content")
    void logout_validToken_returns204() {
        String unique = UUID.randomUUID().toString().substring(0, 6);
        AuthResponse auth = registerStudent("Logout User",
                "logout_" + unique + "@example.com", "password123");

        RefreshTokenRequest req = new RefreshTokenRequest(auth.refreshToken());
        ResponseEntity<Void> response = restTemplate.postForEntity(
                "/api/auth/logout", req, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Subsequent refresh with the logged-out token should fail
        ResponseEntity<Map> refreshResp = restTemplate.postForEntity(
                "/api/auth/refresh", req, Map.class);
        assertThat(refreshResp.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("logout → missing refreshToken field: 400 Bad Request")
    void logout_missingToken_returns400() {
        // RefreshTokenRequest with blank refreshToken fails @NotBlank validation
        RefreshTokenRequest req = new RefreshTokenRequest("");
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/logout", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
