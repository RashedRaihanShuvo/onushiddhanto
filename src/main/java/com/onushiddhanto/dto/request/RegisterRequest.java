package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for student self-registration.
 * {@code grade} and {@code institution} are optional — students can fill them later.
 */
public record RegisterRequest(

        @NotBlank(message = "নাম দেওয়া আবশ্যক")
        @Size(max = 120, message = "নাম সর্বোচ্চ ১২০ অক্ষরের হতে পারবে")
        String name,

        @NotBlank(message = "ইমেইল দেওয়া আবশ্যক")
        @Email(message = "সঠিক ইমেইল ঠিকানা দিন")
        @Size(max = 180, message = "ইমেইল সর্বোচ্চ ১৮০ অক্ষরের হতে পারবে")
        String email,

        @NotBlank(message = "পাসওয়ার্ড দেওয়া আবশ্যক")
        @Size(min = 8, max = 72, message = "পাসওয়ার্ড ৮ থেকে ৭২ অক্ষরের হতে হবে")
        String password,

        /** শ্রেণী (e.g. "Class 9", "HSC 1st Year") — optional */
        @Size(max = 100, message = "শ্রেণীর নাম সর্বোচ্চ ১০০ অক্ষরের হতে পারবে")
        String grade,

        /** ইনস্টিটিউশনের নাম — optional */
        @Size(max = 200, message = "ইনস্টিটিউশনের নাম সর্বোচ্চ ২০০ অক্ষরের হতে পারবে")
        String institution
) {
}
