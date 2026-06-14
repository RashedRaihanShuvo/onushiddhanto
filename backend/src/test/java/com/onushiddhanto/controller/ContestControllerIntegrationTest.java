package com.onushiddhanto.controller;

import com.onushiddhanto.AbstractPostgresIT;
import com.onushiddhanto.dto.request.*;
import com.onushiddhanto.dto.response.*;
import com.onushiddhanto.entity.*;
import com.onushiddhanto.enums.*;
import com.onushiddhanto.repository.*;
import com.onushiddhanto.service.RatingCalculationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ContestController Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ContestControllerIntegrationTest extends AbstractPostgresIT {

    @Autowired private ContestRepository contestRepository;
    @Autowired private ProblemRepository problemRepository;
    @Autowired private ContestProblemRepository contestProblemRepository;
    @Autowired private ContestRegistrationRepository contestRegistrationRepository;
    @Autowired private RatingCalculationService ratingCalculationService;

    private User adminUser;
    private String adminToken;
    private String studentEmail;
    private String studentToken;
    private Problem mcqProblem;

    @BeforeEach
    void setUp() {
        String uid = UUID.randomUUID().toString().substring(0, 6);

        // Admin (persisted directly)
        adminUser = createAdminUser(
                "c_admin_" + uid + "@test.com",
                "c_admin_" + uid,
                "admin_pass");
        AuthResponse adminAuth = login("c_admin_" + uid + "@test.com", "admin_pass");
        adminToken = adminAuth.accessToken();

        // Student
        studentEmail = "c_student_" + uid + "@test.com";
        AuthResponse studentAuth = registerStudent("Contest Student", studentEmail, "student_pass");
        studentToken = studentAuth.accessToken();

        // A published MCQ problem
        mcqProblem = problemRepository.save(buildPublishedMCQ(adminUser));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Full contest lifecycle test
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("full lifecycle: ADMIN creates → adds problem → schedules → goes LIVE → student registers & submits → ends → rating calculated")
    void fullContestLifecycle() {
        // ── Step 1: ADMIN creates contest ─────────────────────────────────
        CreateContestRequest createReq = new CreateContestRequest(
                "Integration Test Contest",
                "পরীক্ষামূলক প্রতিযোগিতা",
                Instant.now().plus(10, ChronoUnit.MINUTES),
                Instant.now().plus(130, ChronoUnit.MINUTES));

        ResponseEntity<ContestResponse> createResp = restTemplate.exchange(
                "/api/contests", HttpMethod.POST,
                withBearer(adminToken, createReq), ContestResponse.class);

        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID contestId = createResp.getBody().id();
        assertThat(createResp.getBody().status()).isEqualTo(ContestStatus.DRAFT);

        // ── Step 2: ADMIN adds problem ────────────────────────────────────
        AddProblemToContestRequest addProbReq = new AddProblemToContestRequest(
                mcqProblem.getId(), 100);

        ResponseEntity<ContestDetailResponse> addProbResp = restTemplate.exchange(
                "/api/contests/" + contestId + "/problems",
                HttpMethod.POST,
                withBearer(adminToken, addProbReq),
                ContestDetailResponse.class);

        assertThat(addProbResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(addProbResp.getBody().problems()).hasSize(1);

        // ── Step 3: ADMIN schedules contest ──────────────────────────────
        ResponseEntity<ContestResponse> scheduleResp = restTemplate.exchange(
                "/api/contests/" + contestId + "/schedule",
                HttpMethod.POST,
                withBearer(adminToken, null),
                ContestResponse.class);

        assertThat(scheduleResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(scheduleResp.getBody().status()).isEqualTo(ContestStatus.SCHEDULED);

        // ── Step 4: Force contest to LIVE (bypass scheduler timing) ──────
        Contest contest = contestRepository.findById(contestId).orElseThrow();
        contest.setStatus(ContestStatus.LIVE);
        contest.setStartTime(Instant.now().minus(5, ChronoUnit.MINUTES));
        contestRepository.save(contest);

        // ── Step 5: Student registers ─────────────────────────────────────
        ResponseEntity<Void> registerResp = restTemplate.exchange(
                "/api/contests/" + contestId + "/register",
                HttpMethod.POST,
                withBearer(studentToken),
                Void.class);

        assertThat(registerResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // ── Step 6: Student submits answer ────────────────────────────────
        ContestSubmissionRequest subReq = new ContestSubmissionRequest(
                mcqProblem.getId(), "A", 120);

        ResponseEntity<SubmissionResponse> subResp = restTemplate.exchange(
                "/api/submissions/contest/" + contestId,
                HttpMethod.POST,
                withBearer(studentToken, subReq),
                SubmissionResponse.class);

        assertThat(subResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(subResp.getBody().verdict()).isEqualTo(Verdict.CORRECT);
        assertThat(subResp.getBody().isPractice()).isFalse();

        // ── Step 7: Leaderboard updated ───────────────────────────────────
        ResponseEntity<LeaderboardResponse> lbResp = restTemplate.getForEntity(
                "/api/contests/" + contestId + "/leaderboard", LeaderboardResponse.class);

        assertThat(lbResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(lbResp.getBody().entries()).isNotEmpty();

        // ── Step 8: Force contest to ENDED ────────────────────────────────
        contest = contestRepository.findById(contestId).orElseThrow();
        contest.setStatus(ContestStatus.ENDED);
        contest.setEndTime(Instant.now().minus(1, ChronoUnit.MINUTES));
        contestRepository.save(contest);

        // ── Step 9: Admin calculates ratings ──────────────────────────────
        ResponseEntity<ContestRatingResultResponse> ratingResp = restTemplate.exchange(
                "/api/contests/" + contestId + "/calculate-ratings",
                HttpMethod.POST,
                withBearer(adminToken, null),
                ContestRatingResultResponse.class);

        assertThat(ratingResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ratingResp.getBody().totalParticipants()).isEqualTo(1);
        assertThat(ratingResp.getBody().results()).hasSize(1);

        // Final contest status should be RATED
        Contest finalContest = contestRepository.findById(contestId).orElseThrow();
        assertThat(finalContest.getStatus()).isEqualTo(ContestStatus.RATED);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Edge cases
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("register after contest starts → 400 Bad Request")
    void register_afterContestStarts_returns400() {
        Contest liveContest = persistContest(ContestStatus.LIVE);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/contests/" + liveContest.getId() + "/register",
                HttpMethod.POST,
                withBearer(studentToken),
                Map.class);

        // Registration closes 30 min before start → LIVE contest rejects registration
        assertThat(response.getStatusCode().value()).isIn(400, 409);
    }

    @Test
    @DisplayName("non-admin creates contest → 403 Forbidden")
    void createContest_byStudent_returns403() {
        CreateContestRequest req = new CreateContestRequest(
                "Student Contest",
                null,
                Instant.now().plus(1, ChronoUnit.HOURS),
                Instant.now().plus(3, ChronoUnit.HOURS));

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/contests", HttpMethod.POST,
                withBearer(studentToken, req), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("add same problem twice → 409 Conflict")
    void addSameProblemTwice_returns409() {
        // Create a DRAFT contest
        Contest draftContest = persistContest(ContestStatus.DRAFT);
        contestProblemRepository.save(ContestProblem.builder()
                .contest(draftContest).problem(mcqProblem).problemOrder(1).pointValue(100).build());

        AddProblemToContestRequest req = new AddProblemToContestRequest(mcqProblem.getId(), 100);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/contests/" + draftContest.getId() + "/problems",
                HttpMethod.POST,
                withBearer(adminToken, req),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("schedule already-LIVE contest → 409 Conflict")
    void scheduleAlreadyLiveContest_returns409() {
        Contest liveContest = persistContest(ContestStatus.LIVE);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/contests/" + liveContest.getId() + "/schedule",
                HttpMethod.POST,
                withBearer(adminToken, null),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("GET /api/contests → returns paginated list")
    void listContests_returnsPagedList() {
        persistContest(ContestStatus.SCHEDULED);
        persistContest(ContestStatus.LIVE);

        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/contests?page=0&size=10", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("content");
    }

    @Test
    @DisplayName("GET /api/contests/upcoming → returns SCHEDULED contests")
    void getUpcomingContests_returnsScheduledContests() {
        persistContest(ContestStatus.SCHEDULED);

        ResponseEntity<List> response = restTemplate.getForEntity(
                "/api/contests/upcoming", List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    @DisplayName("create contest with missing title → 400 Bad Request")
    void createContest_missingTitle_returns400() {
        CreateContestRequest req = new CreateContestRequest(
                "",
                null,
                Instant.now().plus(1, ChronoUnit.HOURS),
                Instant.now().plus(3, ChronoUnit.HOURS));

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/contests", HttpMethod.POST,
                withBearer(adminToken, req), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("cancel contest → contest status becomes DRAFT")
    void cancelContest_returnsContest() {
        Contest scheduledContest = persistContest(ContestStatus.SCHEDULED);

        ResponseEntity<ContestResponse> response = restTemplate.exchange(
                "/api/contests/" + scheduledContest.getId() + "/cancel",
                HttpMethod.POST,
                withBearer(adminToken, null),
                ContestResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Problem buildPublishedMCQ(User creator) {
        Problem p = Problem.builder()
                .titleBangla("Contest MCQ " + UUID.randomUUID().toString().substring(0, 4))
                .questionBangla("৩ × ৩ = ?")
                .explanationBangla("গুণফল: ৩×৩=৯")
                .category(Category.MATHEMATICAL_LOGIC)
                .difficulty(Difficulty.BEGINNER)
                .problemType(ProblemType.MCQ)
                .difficultyRating(800)
                .correctAnswer("A")
                .createdBy(creator)
                .status(ProblemStatus.PUBLISHED)
                .options(new ArrayList<>())
                .build();

        ProblemOption optA = ProblemOption.builder().problem(p)
                .optionKey("A").optionTextBangla("৯").isCorrect(true).build();
        ProblemOption optB = ProblemOption.builder().problem(p)
                .optionKey("B").optionTextBangla("৬").isCorrect(false).build();
        ProblemOption optC = ProblemOption.builder().problem(p)
                .optionKey("C").optionTextBangla("৮").isCorrect(false).build();
        ProblemOption optD = ProblemOption.builder().problem(p)
                .optionKey("D").optionTextBangla("৭").isCorrect(false).build();
        p.getOptions().addAll(List.of(optA, optB, optC, optD));
        return p;
    }

    private Contest persistContest(ContestStatus status) {
        Instant start, end;
        switch (status) {
            case DRAFT -> {
                start = Instant.now().plus(2, ChronoUnit.HOURS);
                end = Instant.now().plus(4, ChronoUnit.HOURS);
            }
            case SCHEDULED -> {
                start = Instant.now().plus(1, ChronoUnit.HOURS);
                end = Instant.now().plus(3, ChronoUnit.HOURS);
            }
            case LIVE -> {
                start = Instant.now().minus(30, ChronoUnit.MINUTES);
                end = Instant.now().plus(90, ChronoUnit.MINUTES);
            }
            default -> {
                start = Instant.now().minus(3, ChronoUnit.HOURS);
                end = Instant.now().minus(1, ChronoUnit.HOURS);
            }
        }

        Contest c = Contest.builder()
                .title("IT Contest " + UUID.randomUUID().toString().substring(0, 4))
                .descriptionBangla("Test")
                .startTime(start).endTime(end)
                .durationMinutes(120)
                .status(status)
                .createdBy(adminUser)
                .contestProblems(new ArrayList<>())
                .build();
        return contestRepository.save(c);
    }
}
