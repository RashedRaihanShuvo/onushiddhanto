package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.ContestRatingResultResponse;
import com.onushiddhanto.dto.response.RatingUpdateResponse;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.entity.User;

import java.util.UUID;

public interface RatingCalculationService {

    /**
     * Updates a student's category sub-rating after a practice submission.
     *
     * <p>CORRECT: Elo-style gain against the problem's difficulty rating (min +5).
     * WRONG: fixed -10 penalty. Overall rating is unchanged by practice.</p>
     *
     * @return the category rating delta that was applied
     */
    RatingUpdateResponse updateCategoryRatingForPractice(Submission submission, Problem problem, User student);

    /**
     * Calculates and persists contest ratings for all participants after a contest ends.
     *
     * <p>Algorithm overview:
     * <ol>
     *   <li>Score each participant: base = problem.difficultyRating,
     *       time bonus = up to +200, wrong penalty = -50 per wrong attempt.</li>
     *   <li>Rank participants by total score (descending); ties broken by total solve time.</li>
     *   <li>Compute each participant's "seed" (expected rank) from pre-contest ratings
     *       using the Elo win-probability formula.</li>
     *   <li>Rating delta = (seed − actualRank) × 400 / N, clamped to [−300, +300].
     *       Students with rating &lt; 1000 receive a ×1.5 fast-learning multiplier.</li>
     *   <li>Persist RatingHistory rows and update User.overallRating in bulk.</li>
     * </ol></p>
     *
     * <p>Idempotent: throws {@link com.onushiddhanto.exception.InvalidProblemStateException}
     * if ratings were already calculated for this contest.</p>
     *
     * @param contestId the contest whose ratings to calculate
     * @return full standings with rating deltas for every participant
     */
    ContestRatingResultResponse calculateContestRatings(UUID contestId);
}
