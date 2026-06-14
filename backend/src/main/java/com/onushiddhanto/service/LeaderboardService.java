package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.LeaderboardResponse;

import java.util.UUID;

public interface LeaderboardService {

    /**
     * Computes the real-time leaderboard for a contest.
     *
     * <p>Only registered participants appear on the board.
     * Scoring per problem:
     * <pre>
     *   score = pointValue + max(0, (1 − timeFraction) × 200) − wrongBefore × 50
     *   timeFraction = firstCorrectTimeTaken / contestDurationSeconds
     * </pre>
     * Sorted by totalScore DESC, then by lastSolveTime ASC.</p>
     *
     * <p>Designed to remain fast with 1000+ participants:
     * all data is fetched in 3 bulk queries then computed in O(S + P log P).</p>
     *
     * @param contestId the contest whose leaderboard to compute
     * @return ranked entries for every registered participant
     */
    LeaderboardResponse getLeaderboard(UUID contestId);
}
