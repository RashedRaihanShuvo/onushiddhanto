package com.onushiddhanto.controller;

import com.onushiddhanto.dto.response.GlobalLeaderboardEntryResponse;
import com.onushiddhanto.dto.response.MyRankResponse;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.service.GlobalLeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final GlobalLeaderboardService globalLeaderboardService;

    /**
     * GET /api/leaderboard
     * Overall rating leaderboard across all students, paginated.
     * Results are cached for 10 minutes.
     */
    @GetMapping
    public ResponseEntity<Page<GlobalLeaderboardEntryResponse>> getLeaderboard(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(globalLeaderboardService.getLeaderboard(pageable));
    }

    /**
     * GET /api/leaderboard/category/{cat}
     * Leaderboard filtered to a single problem category, ordered by
     * the student's sub-rating for that category.
     */
    @GetMapping("/category/{cat}")
    public ResponseEntity<Page<GlobalLeaderboardEntryResponse>> getCategoryLeaderboard(
            @PathVariable Category cat,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(globalLeaderboardService.getCategoryLeaderboard(cat, pageable));
    }

    /**
     * GET /api/leaderboard/my-rank
     * Returns the authenticated student's global rank and per-category ranks.
     */
    @GetMapping("/my-rank")
    public ResponseEntity<MyRankResponse> getMyRank(Authentication auth) {
        return ResponseEntity.ok(globalLeaderboardService.getMyRank(auth.getName()));
    }
}
