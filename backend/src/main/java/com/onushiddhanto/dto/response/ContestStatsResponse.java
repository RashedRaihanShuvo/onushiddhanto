package com.onushiddhanto.dto.response;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ContestStatsResponse(
        UUID contestId,
        String contestTitle,
        Instant startTime,
        Instant endTime,
        int durationMinutes,
        long totalRegistered,
        int totalParticipants,
        int totalProblems,
        int totalSubmissions,
        /** problemOrder (1-based) → number of unique participants who solved it. */
        Map<Integer, Long> solvesPerProblem
) {}
