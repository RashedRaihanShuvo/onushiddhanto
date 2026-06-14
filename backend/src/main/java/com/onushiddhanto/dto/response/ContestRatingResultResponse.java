package com.onushiddhanto.dto.response;

import java.util.List;
import java.util.UUID;

/**
 * Full standings + rating delta summary returned after contest rating calculation.
 *
 * <p>Each {@code ParticipantResult} entry contains the student's contest score,
 * their rank, the expected rank the algorithm predicted from pre-contest ratings,
 * and the resulting rating change applied to their overall rating.</p>
 */
public record ContestRatingResultResponse(
        UUID contestId,
        String contestTitle,
        int totalParticipants,
        List<ParticipantResult> results
) {

    public record ParticipantResult(
            UUID userId,
            String userName,
            double contestScore,
            int actualRank,
            double expectedRank,
            int ratingBefore,
            int ratingAfter,
            int ratingDelta
    ) {}
}
