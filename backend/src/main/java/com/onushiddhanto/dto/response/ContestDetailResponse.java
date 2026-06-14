package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.ContestStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ContestDetailResponse(
        UUID id,
        String title,
        String descriptionBangla,
        Instant startTime,
        Instant endTime,
        int durationMinutes,
        ContestStatus status,
        long totalRegistered,
        boolean isRegistered,
        /** Null when contest is DRAFT/SCHEDULED and caller is not admin. */
        List<ContestProblemInfo> problems,
        Instant createdAt
) {

    public record ContestProblemInfo(
            UUID problemId,
            String titleBangla,
            String category,
            String difficulty,
            int problemOrder,
            int pointValue,
            int difficultyRating
    ) {}
}
