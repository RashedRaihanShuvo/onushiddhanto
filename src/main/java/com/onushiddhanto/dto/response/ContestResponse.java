package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.ContestStatus;

import java.time.Instant;
import java.util.UUID;

public record ContestResponse(
        UUID id,
        String title,
        String descriptionBangla,
        Instant startTime,
        Instant endTime,
        int durationMinutes,
        ContestStatus status,
        int totalProblems,
        long totalRegistered,
        Instant createdAt
) {}
