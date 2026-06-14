package com.onushiddhanto;

import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for all integration tests.
 * Starts a shared PostgreSQL container for the test suite and
 * provides helpers for authentication and HTTP calls.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("it")
public abstract class AbstractPostgresIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("onushiddhanto_it")
            .withUsername("it_user")
            .withPassword("it_pass");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Driver class — not needed for spring-boot-starter-data-jpa + postgresql driver,
        // but explicit is safer in multi-datasource configs
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    protected TestRestTemplate restTemplate;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    // ── Auth helpers ──────────────────────────────────────────────────────────

    /** Register a new student via the public API and return the token pair. */
    protected AuthResponse registerStudent(String name, String email, String password) {
        RegisterRequest req = new RegisterRequest(name, null, email, password, null, null);
        ResponseEntity<AuthResponse> resp = restTemplate.postForEntity(
                "/api/auth/register", req, AuthResponse.class);
        return resp.getBody();
    }

    /** Login via the public API and return the token pair. */
    protected AuthResponse login(String email, String password) {
        LoginRequest req = new LoginRequest(email, password);
        ResponseEntity<AuthResponse> resp = restTemplate.postForEntity(
                "/api/auth/login", req, AuthResponse.class);
        return resp.getBody();
    }

    /**
     * Directly persist an admin user (bypassing the public registration API
     * which only creates STUDENT accounts).
     */
    protected User createAdminUser(String email, String username, String password) {
        User admin = User.builder()
                .name("Test Admin")
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .overallRating(1500)
                .enabled(true)
                .build();
        return userRepository.save(admin);
    }

    /** Build an HttpEntity with Bearer Authorization header. */
    protected <T> HttpEntity<T> withBearer(String token, T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    /** Build an HttpEntity with Bearer Authorization header and no body. */
    protected HttpEntity<Void> withBearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(headers);
    }
}
