package com.onushiddhanto.controller;

import com.onushiddhanto.dto.response.ContestRatingResultResponse;
import com.onushiddhanto.service.RatingCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Admin-only operations on contests.
 *
 * <p>The rating calculation endpoint transitions the contest to ENDED and runs
 * the full Codeforces-inspired rating engine in a single atomic transaction.
 * It is idempotent-guarded: calling it twice on the same contest returns 400.</p>
 */
@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
public class ContestAdminController {

    private final RatingCalculationService ratingCalculationService;

    /**
     * POST /api/contests/{contestId}/calculate-ratings
     *
     * <p>Ends the contest (if not already ENDED) and calculates + persists
     * rating changes for every participant. Returns the full final standings
     * with each student's score, actual rank, expected rank, and rating delta.</p>
     *
     * <p>Access: ADMIN only.</p>
     */
    @PostMapping("/{contestId}/calculate-ratings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestRatingResultResponse> calculateRatings(
            @PathVariable UUID contestId) {

        ContestRatingResultResponse result =
                ratingCalculationService.calculateContestRatings(contestId);

        return ResponseEntity.ok(result);
    }
}
