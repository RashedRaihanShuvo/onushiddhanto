package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for token refresh and logout — carries the refresh token string.
 */
public record RefreshTokenRequest(

        @NotBlank(message = "রিফ্রেশ টোকেন দেওয়া আবশ্যক")
        String refreshToken
) {
}
