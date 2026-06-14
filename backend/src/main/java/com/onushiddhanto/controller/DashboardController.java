package com.onushiddhanto.controller;

import com.onushiddhanto.dto.response.ActivitySummaryResponse;
import com.onushiddhanto.dto.response.DashboardResponse;
import com.onushiddhanto.dto.response.DashboardStatsResponse;
import com.onushiddhanto.dto.response.ImprovementGraphResponse;
import com.onushiddhanto.dto.response.WeakTopicResponse;
import com.onushiddhanto.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/dashboard
     * Single-call endpoint returning all personalised dashboard data:
     * rating, rank, streak, recent submissions, upcoming contests,
     * recommendations, and 6-month rating history.
     */
    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getDashboard(auth.getName()));
    }

    /**
     * GET /api/dashboard/stats
     * Compact stats snapshot: rating, rank, solve counts, accuracy, streak,
     * and category breakdowns.
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse> getStats(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getStats(auth.getName()));
    }

    /**
     * GET /api/dashboard/activity
     * Day-by-day submission activity for the last 30 days (Dhaka timezone).
     */
    @GetMapping("/activity")
    public ResponseEntity<ActivitySummaryResponse> getActivity(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getActivity(auth.getName()));
    }

    /**
     * GET /api/dashboard/improvement
     * Rating change history over the last 6 months — overall and per-category —
     * suitable for rendering a multi-line chart on the frontend.
     */
    @GetMapping("/improvement")
    public ResponseEntity<ImprovementGraphResponse> getImprovementGraph(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getImprovementGraph(auth.getName()));
    }

    /**
     * GET /api/dashboard/weak-topics
     * Categories where the student's sub-rating lags furthest behind their
     * overall rating, sorted by gap descending.
     */
    @GetMapping("/weak-topics")
    public ResponseEntity<List<WeakTopicResponse>> getWeakTopics(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getWeakTopics(auth.getName()));
    }
}
