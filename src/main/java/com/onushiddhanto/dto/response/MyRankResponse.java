package com.onushiddhanto.dto.response;

import java.util.Map;
import java.util.UUID;

public record MyRankResponse(
        UUID userId,
        String username,
        String name,
        int overallRating,
        long globalRank,
        long totalStudents,
        Map<String, Long> categoryRanks
) {
}
