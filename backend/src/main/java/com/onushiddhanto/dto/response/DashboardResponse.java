package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.Verdict;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record DashboardResponse(
        int overallRating,
        long globalRank,
        Map<String, Integer> categoryRatings,
        int totalSolved,
        int totalSubmissions,
        double accuracy,
        Map<String, Integer> solvedByCategory,
        int currentStreak,
        List<RecentSubmissionEntry> recentSubmissions,
        List<UpcomingContestEntry> upcomingContests,
        List<ProblemSummaryResponse> recommendedProblems,
        List<RatingHistoryEntry> ratingHistory
) {

    public record RecentSubmissionEntry(
            UUID submissionId,
            UUID problemId,
            String problemTitle,
            String category,
            Verdict verdict,
            int timeTakenSeconds,
            Instant submittedAt
    ) {}

    public record UpcomingContestEntry(
            UUID id,
            String title,
            Instant startTime,
            Instant endTime,
            int durationMinutes,
            ContestStatus status
    ) {}

    public record RatingHistoryEntry(
            Instant recordedAt,
            int rating
    ) {}
}
