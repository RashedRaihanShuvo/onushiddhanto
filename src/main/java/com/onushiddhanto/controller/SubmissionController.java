package com.onushiddhanto.controller;

import com.onushiddhanto.dto.request.ContestSubmissionRequest;
import com.onushiddhanto.dto.request.PracticeSubmissionRequest;
import com.onushiddhanto.dto.response.SubmissionResponse;
import com.onushiddhanto.dto.response.SubmissionStatsResponse;
import com.onushiddhanto.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    /**
     * POST /api/submissions/practice
     *
     * <p>Student submits an answer to a practice problem. Returns the verdict
     * immediately along with the correct answer, explanation, and the category
     * sub-rating change. Overall rating is not affected by practice.</p>
     */
    @PostMapping("/practice")
    public ResponseEntity<SubmissionResponse> submitPractice(
            @Valid @RequestBody PracticeSubmissionRequest request,
            Authentication auth) {

        SubmissionResponse response = submissionService.submitPractice(request, auth.getName());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.submissionId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * POST /api/submissions/contest/{contestId}
     *
     * <p>Student submits an answer inside a LIVE contest. The contest must be
     * in LIVE status; otherwise 409 is returned. Multiple submissions to the
     * same problem are allowed but each wrong attempt adds a penalty to the
     * contest score. Rating changes are applied in bulk after the contest ends.</p>
     */
    @PostMapping("/contest/{contestId}")
    public ResponseEntity<SubmissionResponse> submitContest(
            @PathVariable UUID contestId,
            @Valid @RequestBody ContestSubmissionRequest request,
            Authentication auth) {

        SubmissionResponse response =
                submissionService.submitContest(request, contestId, auth.getName());

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/submissions/{id}")
                .buildAndExpand(response.submissionId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * GET /api/submissions/my
     *
     * <p>Returns the authenticated student's full submission history, newest first,
     * paginated (default 20 per page).</p>
     */
    @GetMapping("/my")
    public ResponseEntity<Page<SubmissionResponse>> getMySubmissions(
            @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC)
            Pageable pageable,
            Authentication auth) {

        return ResponseEntity.ok(
                submissionService.getMySubmissions(auth.getName(), pageable));
    }

    /**
     * GET /api/submissions/my/stats
     *
     * <p>Summary statistics for the authenticated student: total submissions,
     * accuracy percentage, unique problems solved, average solve time,
     * current overall rating, and per-category sub-ratings.</p>
     */
    @GetMapping("/my/stats")
    public ResponseEntity<SubmissionStatsResponse> getMyStats(Authentication auth) {
        return ResponseEntity.ok(submissionService.getMyStats(auth.getName()));
    }

    /**
     * GET /api/submissions/problem/{problemId}
     *
     * <p>All submissions by the authenticated student on a specific problem,
     * newest first. Useful for showing a student their own attempt history.</p>
     */
    @GetMapping("/problem/{problemId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsForProblem(
            @PathVariable UUID problemId,
            Authentication auth) {

        return ResponseEntity.ok(
                submissionService.getSubmissionsForProblem(problemId, auth.getName()));
    }
}
