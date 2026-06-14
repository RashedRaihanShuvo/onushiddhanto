package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.LoginRequest;
import com.onushiddhanto.dto.request.RegisterRequest;
import com.onushiddhanto.dto.response.AuthResponse;

/**
 * Authentication use cases: registration and login.
 */
public interface AuthService {

    /**
     * Registers a new student account and returns an access token.
     *
     * @throws com.onushiddhanto.exception.DuplicateResourceException
     *         if the email is already in use
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates credentials and returns an access token.
     *
     * @throws org.springframework.security.core.AuthenticationException
     *         if the credentials are invalid
     */
    AuthResponse login(LoginRequest request);
}
