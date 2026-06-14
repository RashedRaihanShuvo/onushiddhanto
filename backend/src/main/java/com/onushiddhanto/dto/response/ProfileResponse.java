package com.onushiddhanto.dto.response;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ProfileResponse(
        UUID id,
        String username,
        String name,
        String grade,
        String institution,
        String bio,
        int overallRating,
        int totalSolved,
        int totalSubmissions,
        int contestsParticipated,
        Map<String, Integer> categoryRatings,
        Instant joinedAt
) {
}
