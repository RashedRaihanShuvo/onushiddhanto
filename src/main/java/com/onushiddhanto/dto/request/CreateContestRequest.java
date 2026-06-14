package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateContestRequest(

        @NotBlank(message = "কন্টেস্টের শিরোনাম দিতে হবে")
        @Size(max = 300, message = "শিরোনাম সর্বোচ্চ ৩০০ অক্ষর হতে পারবে")
        String title,

        String descriptionBangla,

        @NotNull(message = "শুরুর সময় দিতে হবে")
        @Future(message = "শুরুর সময় ভবিষ্যতে হতে হবে")
        Instant startTime,

        @NotNull(message = "শেষ হওয়ার সময় দিতে হবে")
        Instant endTime
) {}
