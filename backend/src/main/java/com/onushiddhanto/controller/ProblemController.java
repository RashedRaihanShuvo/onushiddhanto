package com.onushiddhanto.controller;

import com.onushiddhanto.dto.request.CreateProblemRequest;
import com.onushiddhanto.dto.request.UpdateProblemRequest;
import com.onushiddhanto.dto.response.ProblemDetailResponse;
import com.onushiddhanto.dto.response.ProblemResponse;
import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;
import com.onushiddhanto.service.ProblemService;
import com.onushiddhanto.service.RecommendationService;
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

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
public class ProblemController {

    private static final int RECOMMENDATION_LIMIT = 10;

    private final ProblemService problemService;
    private final RecommendationService recommendationService;

    // ── POST /api/problems ────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ProblemDetailResponse> create(
            @Valid @RequestBody CreateProblemRequest request,
            Authentication auth
    ) {
        ProblemDetailResponse body = problemService.createProblem(request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(body.id()).toUri();
        return ResponseEntity.created(location).body(body);
    }

    // ── PUT /api/problems/{id} ────────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<ProblemDetailResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProblemRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(problemService.updateProblem(id, request, auth.getName()));
    }

    // ── DELETE /api/problems/{id} ─────────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            Authentication auth
    ) {
        problemService.deleteProblem(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    // ── POST /api/problems/{id}/publish ───────────────────────────────────────

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProblemDetailResponse> publish(@PathVariable UUID id) {
        return ResponseEntity.ok(problemService.publishProblem(id));
    }

    // ── GET /api/problems ─────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<Page<ProblemSummaryResponse>> list(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) ProblemType type,
            @RequestParam(required = false) ProblemStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth
    ) {
        boolean privileged = isPrivileged(auth);
        String email = resolveEmail(auth);
        Page<ProblemSummaryResponse> page = problemService.listProblems(
                category, difficulty, type, status, pageable, email, privileged);
        return ResponseEntity.ok(page);
    }

    // ── GET /api/problems/random ──────────────────────────────────────────────

    @GetMapping("/random")
    public ResponseEntity<ProblemResponse> random(Authentication auth) {
        return ResponseEntity.ok(problemService.getRandomProblem(auth.getName()));
    }

    // ── GET /api/problems/recommended ────────────────────────────────────────

    @GetMapping("/recommended")
    public ResponseEntity<List<ProblemSummaryResponse>> recommended(
            @RequestParam(defaultValue = "10") int limit,
            Authentication auth
    ) {
        int safeLimit = Math.min(Math.max(limit, 1), RECOMMENDATION_LIMIT);
        return ResponseEntity.ok(recommendationService.getRecommendations(auth.getName(), safeLimit));
    }

    // ── GET /api/problems/{id} ────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(
            @PathVariable UUID id,
            Authentication auth
    ) {
        if (isPrivileged(auth)) {
            return ResponseEntity.ok(problemService.getProblemForAdmin(id));
        }
        return ResponseEntity.ok(problemService.getProblemForUser(id, resolveEmail(auth)));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private boolean isPrivileged(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN") || a.equals("ROLE_PROBLEM_SETTER"));
    }

    private String resolveEmail(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        String name = auth.getName();
        // AnonymousAuthenticationToken has "anonymousUser" as name
        return "anonymousUser".equals(name) ? null : name;
    }
}
