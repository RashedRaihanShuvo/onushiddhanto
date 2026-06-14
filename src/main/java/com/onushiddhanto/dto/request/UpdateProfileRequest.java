package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @Size(max = 120, message = "নাম সর্বোচ্চ ১২০ অক্ষরের হতে পারবে")
        String name,

        @Size(min = 3, max = 50, message = "ইউজারনেম ৩ থেকে ৫০ অক্ষরের হতে হবে")
        @Pattern(regexp = "^[a-zA-Z0-9_]*$",
                 message = "ইউজারনেমে শুধু ইংরেজি অক্ষর, সংখ্যা ও আন্ডারস্কোর ব্যবহার করা যাবে")
        String username,

        @Size(max = 100, message = "শ্রেণীর নাম সর্বোচ্চ ১০০ অক্ষরের হতে পারবে")
        String grade,

        @Size(max = 200, message = "ইনস্টিটিউশনের নাম সর্বোচ্চ ২০০ অক্ষরের হতে পারবে")
        String institution,

        @Size(max = 500, message = "বায়ো সর্বোচ্চ ৫০০ অক্ষরের হতে পারবে")
        String bio
) {
}
