package com.onushiddhanto.controller;

import com.onushiddhanto.dto.request.AddProblemToContestRequest;
import com.onushiddhanto.dto.request.CreateContestRequest;
import com.onushiddhanto.dto.response.ContestDetailResponse;
import com.onushiddhanto.dto.response.ContestParticipationStatusResponse;
import com.onushiddhanto.dto.response.ContestRatingResultResponse;
import com.onushiddhanto.dto.response.ContestResponse;
import com.onushiddhanto.dto.response.ContestStatsResponse;
import com.onushiddhanto.dto.response.LeaderboardResponse;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.service.ContestService;
import com.onushiddhanto.service.LeaderboardService;
import com.onushiddhanto.service.RatingCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Full contest API: management (ADMIN), browsing (public), and participation (STUDENT).
 *
 * <p>Role summary:
 * <ul>
 *   <li>ADMIN — all write operations + rating calculation</li>
 *   <li>STUDENT — register, view own participation status</li>
 *   <li>Anyone (authenticated or not) — list, detail, leaderboard, upcoming</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService contestService;
    private final LeaderboardService leaderboardService;
    private final RatingCalculationService ratingCalculationService;

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN — Contest management
    // ═══════════════════════════════════════════════════════════════════════════

    /** POST /api/contests — contest তৈরি */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestResponse> create(
            @Valid @RequestBody CreateContestRequest request,
            Authentication auth) {

        ContestResponse body = contestService.createContest(request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.id()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    /** PUT /api/contests/{id} — contest update (DRAFT/SCHEDULED অবস্থায়) */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody CreateContestRequest request) {

        return ResponseEntity.ok(contestService.updateContest(id, request));
    }

    /** POST /api/contests/{id}/problems — contest-এ problem add */
    @PostMapping("/{id}/problems")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestDetailResponse> addProblem(
            @PathVariable UUID id,
            @Valid @RequestBody AddProblemToContestRequest request) {

        return ResponseEntity.ok(contestService.addProblem(id, request));
    }

    /** DELETE /api/contests/{id}/problems/{pid} — problem remove */
    @DeleteMapping("/{id}/problems/{pid}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeProblem(
            @PathVariable UUID id,
            @PathVariable UUID pid) {

        contestService.removeProblem(id, pid);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/contests/{id}/schedule — DRAFT → SCHEDULED */
    @PostMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestResponse> schedule(@PathVariable UUID id) {
        return ResponseEntity.ok(contestService.scheduleContest(id));
    }

    /** POST /api/contests/{id}/cancel — SCHEDULED → DRAFT (unschedule) */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestResponse> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(contestService.cancelContest(id));
    }

    /**
     * POST /api/contests/{id}/calculate-ratings
     * Admin-triggered rating calculation (fallback if scheduler fails).
     */
    @PostMapping("/{id}/calculate-ratings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestRatingResultResponse> calculateRatings(@PathVariable UUID id) {
        return ResponseEntity.ok(ratingCalculationService.calculateContestRatings(id));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PUBLIC — Contest browsing
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * GET /api/contests?status=LIVE
     * filter: SCHEDULED (upcoming), LIVE, ENDED, RATED — null means all public.
     */
    @GetMapping
    public ResponseEntity<Page<ContestResponse>> list(
            @RequestParam(required = false) ContestStatus status,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.ASC)
            Pageable pageable) {

        return ResponseEntity.ok(contestService.listContests(status, pageable));
    }

    /** GET /api/contests/upcoming — পরবর্তী SCHEDULED contests */
    @GetMapping("/upcoming")
    public ResponseEntity<List<ContestResponse>> upcoming() {
        return ResponseEntity.ok(contestService.getUpcomingContests());
    }

    /** GET /api/contests/{id} — contest detail */
    @GetMapping("/{id}")
    public ResponseEntity<ContestDetailResponse> detail(
            @PathVariable UUID id,
            Authentication auth) {

        String email = resolveEmail(auth);
        boolean admin = isAdmin(auth);
        return ResponseEntity.ok(contestService.getContestDetail(id, email, admin));
    }

    /**
     * GET /api/contests/{id}/problems
     * সমস্যাগুলো শুধু LIVE/ENDED/RATED অবস্থায় দেখা যাবে।
     */
    @GetMapping("/{id}/problems")
    public ResponseEntity<List<ContestDetailResponse.ContestProblemInfo>> problems(
            @PathVariable UUID id,
            Authentication auth) {

        return ResponseEntity.ok(contestService.getContestProblems(id, isAdmin(auth)));
    }

    /** GET /api/contests/{id}/leaderboard — real-time leaderboard */
    @GetMapping("/{id}/leaderboard")
    public ResponseEntity<LeaderboardResponse> leaderboard(@PathVariable UUID id) {
        return ResponseEntity.ok(leaderboardService.getLeaderboard(id));
    }

    /** GET /api/contests/{id}/stats — contest শেষে summary (ADMIN) */
    @GetMapping("/{id}/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContestStatsResponse> stats(@PathVariable UUID id) {
        return ResponseEntity.ok(contestService.getContestStats(id));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STUDENT — Participation
    // ═══════════════════════════════════════════════════════════════════════════

    /** POST /api/contests/{id}/register — contest-এ register */
    @PostMapping("/{id}/register")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> register(
            @PathVariable UUID id,
            Authentication auth) {

        contestService.registerForContest(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    /** GET /api/contests/{id}/my-status — নিজের participation status */
    @GetMapping("/{id}/my-status")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'PROBLEM_SETTER')")
    public ResponseEntity<ContestParticipationStatusResponse> myStatus(
            @PathVariable UUID id,
            Authentication auth) {

        return ResponseEntity.ok(contestService.getMyStatus(id, auth.getName()));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private boolean isAdmin(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    private String resolveEmail(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        String name = auth.getName();
        return "anonymousUser".equals(name) ? null : name;
    }
}
