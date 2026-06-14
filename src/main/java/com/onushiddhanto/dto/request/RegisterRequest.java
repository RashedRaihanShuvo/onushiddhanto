package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for student self-registration.
 */
public record RegisterRequest(

        @NotBlank(message = "নাম দেওয়া আবশ্যক")
        @Size(max = 120, message = "নাম সর্বোচ্চ ১২০ অক্ষরের হতে পারবে")
        String name,

        @NotBlank(message = "ইমেইল দেওয়া আবশ্যক")
        @Email(message = "সঠিক ইমেইল দিন")
        @Size(max = 180)
        String email,

        @NotBlank(message = "পাসওয়ার্ড দেওয়া আবশ্যক")
        @Size(min = 8, max = 72, message = "পাসওয়ার্ড ৮ থেকে ৭২ অক্ষরের হতে হবে")
        String password
) {
}
