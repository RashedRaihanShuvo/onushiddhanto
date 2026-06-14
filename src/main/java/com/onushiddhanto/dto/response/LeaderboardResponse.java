package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.ContestStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LeaderboardResponse(
        UUID contestId,
        String contestTitle,
        ContestStatus contestStatus,
        int totalParticipants,
        Instant generatedAt,
        List<LeaderboardEntry> entries
) {

    /**
     * One row per registered participant.
     *
     * <p>Ranked by {@code totalScore} descending; ties broken by
     * {@code lastSolveTime} ascending (earliest last-solve wins).</p>
     */
    public record LeaderboardEntry(
            int rank,
            UUID studentId,
            String studentName,
            int totalScore,
            int solveCount,
            /** Time of the participant's most recent correct submission; null if unsolved. */
            Instant lastSolveTime
    ) {}
}
