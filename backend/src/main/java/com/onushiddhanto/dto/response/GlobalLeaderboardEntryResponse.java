package com.onushiddhanto.dto.response;

import java.util.UUID;

public record GlobalLeaderboardEntryResponse(
        long rank,
        UUID userId,
        String username,
        String name,
        String grade,
        String institution,
        int overallRating,
        int totalSolved,
        int contestsParticipated
) {
}
