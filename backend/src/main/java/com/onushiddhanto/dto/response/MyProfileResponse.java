package com.onushiddhanto.dto.response;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MyProfileResponse(
        UUID id,
        String username,
        String name,
        String email,
        String grade,
        String institution,
        String bio,
        int overallRating,
        int totalSolved,
        int totalSubmissions,
        int contestsParticipated,
        Integer avgSolveTimeSeconds,
        Map<String, Integer> categoryRatings,
        Instant joinedAt
) {
}
