package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload for login / token issuance.
 */
public record LoginRequest(

        @NotBlank(message = "ইমেইল দেওয়া আবশ্যক")
        @Email(message = "সঠিক ইমেইল দিন")
        String email,

        @NotBlank(message = "পাসওয়ার্ড দেওয়া আবশ্যক")
        String password
) {
}
