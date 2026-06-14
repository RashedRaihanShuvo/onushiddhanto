package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.ContestStatus;

import java.time.Instant;
import java.util.UUID;

public record ContestParticipationStatusResponse(
        UUID contestId,
        String contestTitle,
        ContestStatus contestStatus,
        boolean isRegistered,
        Instant registeredAt,
        int solveCount,
        int totalScore
) {}
