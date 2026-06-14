package com.onushiddhanto.dto.response;

import java.util.Map;

public record DashboardStatsResponse(
        int overallRating,
        long globalRank,
        int totalSolved,
        int totalSubmissions,
        double accuracy,
        Integer avgSolveTimeSeconds,
        int currentStreak,
        Map<String, Integer> categoryRatings,
        Map<String, Integer> solvedByCategory
) {
}
