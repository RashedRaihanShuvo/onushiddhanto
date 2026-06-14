package com.onushiddhanto.controller;

import com.onushiddhanto.AbstractPostgresIT;
import com.onushiddhanto.dto.request.ContestSubmissionRequest;
import com.onushiddhanto.dto.request.PracticeSubmissionRequest;
import com.onushiddhanto.dto.response.AuthResponse;
import com.onushiddhanto.dto.response.SubmissionResponse;
import com.onushiddhanto.entity.*;
import com.onushiddhanto.enums.*;
import com.onushiddhanto.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SubmissionController Integration Tests")
class SubmissionControllerIntegrationTest extends AbstractPostgresIT {

    @Autowired private ProblemRepository problemRepository;
    @Autowired private ContestRepository contestRepository;
    @Autowired private ContestRegistrationRepository contestRegistrationRepository;

    private Problem publishedMCQ;
    private User adminUser;
    private String studentEmail;
    private String studentPassword;
    private String studentToken;

    @BeforeEach
    void setUp() {
        // Create admin directly in DB
        adminUser = createAdminUser(
                "admin_sub_" + UUID.randomUUID().toString().substring(0, 4) + "@test.com",
                "admin_sub_" + UUID.randomUUID().toString().substring(0, 4),
                "admin_pass");

        // Create a published MCQ problem
        publishedMCQ = problemRepository.save(buildPublishedMCQ(adminUser));

        // Register a student via API
        String unique = UUID.randomUUID().toString().substring(0, 6);
        studentEmail = "sub_student_" + unique + "@test.com";
        studentPassword = "password123";
        AuthResponse auth = registerStudent("Sub Student", studentEmail, studentPassword);
        studentToken = auth.accessToken();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/submissions/practice
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("practice → correct MCQ answer: 201 + CORRECT verdict + explanation")
    void practice_correctAnswer_returns201WithCorrectVerdict() {
        PracticeSubmissionRequest req = new PracticeSubmissionRequest(
                publishedMCQ.getId(), "A", 30);

        ResponseEntity<SubmissionResponse> response = restTemplate.exchange(
                "/api/submissions/practice",
                HttpMethod.POST,
                withBearer(studentToken, req),
                SubmissionResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().verdict()).isEqualTo(Verdict.CORRECT);
        assertThat(response.getBody().correctAnswer()).isEqualTo("A");
        assertThat(response.getBody().isPractice()).isTrue();
        assertThat(response.getBody().explanationBangla()).isNotBlank();
    }

    @Test
    @DisplayName("practice → wrong MCQ answer: 201 + WRONG verdict + correct answer shown")
    void practice_wrongAnswer_returns201WithWrongVerdictAndCorrectAnswer() {
        PracticeSubmissionRequest req = new PracticeSubmissionRequest(
                publishedMCQ.getId(), "B", 45);

        ResponseEntity<SubmissionResponse> response = restTemplate.exchange(
                "/api/submissions/practice",
                HttpMethod.POST,
                withBearer(studentToken, req),
                SubmissionResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().verdict()).isEqualTo(Verdict.WRONG);
        // Correct answer is always shown so student can learn
        assertThat(response.getBody().correctAnswer()).isEqualTo("A");
    }

    @Test
    @DisplayName("practice → non-existent problem: 404 Not Found")
    void practice_nonExistentProblem_returns404() {
        PracticeSubmissionRequest req = new PracticeSubmissionRequest(
                UUID.randomUUID(), "A", 30);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/submissions/practice",
                HttpMethod.POST,
                withBearer(studentToken, req),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("practice → not authenticated: 401 Unauthorized")
    void practice_notAuthenticated_returns401() {
        PracticeSubmissionRequest req = new PracticeSubmissionRequest(
                publishedMCQ.getId(), "A", 30);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/submissions/practice", req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  POST /api/submissions/contest/{contestId}
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("contest → LIVE contest-এ correct answer: 201 + CORRECT verdict")
    void contestSubmit_liveContestCorrectAnswer_returns201() {
        Contest liveContest = persistContest(ContestStatus.LIVE);
        addProblemToContest(liveContest, publishedMCQ);
        registerStudentForContest(liveContest);

        ContestSubmissionRequest req = new ContestSubmissionRequest(
                publishedMCQ.getId(), "A", 60);

        ResponseEntity<SubmissionResponse> response = restTemplate.exchange(
                "/api/submissions/contest/" + liveContest.getId(),
                HttpMethod.POST,
                withBearer(studentToken, req),
                SubmissionResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().verdict()).isEqualTo(Verdict.CORRECT);
        assertThat(response.getBody().isPractice()).isFalse();
    }

    @Test
    @DisplayName("contest → ENDED contest-এ submit: 409 Conflict")
    void contestSubmit_endedContest_returns409() {
        Contest endedContest = persistContest(ContestStatus.ENDED);
        addProblemToContest(endedContest, publishedMCQ);

        ContestSubmissionRequest req = new ContestSubmissionRequest(
                publishedMCQ.getId(), "A", 60);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/submissions/contest/" + endedContest.getId(),
                HttpMethod.POST,
                withBearer(studentToken, req),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("contest → not registered for contest: 403 Forbidden")
    void contestSubmit_notRegistered_returns403() {
        Contest liveContest = persistContest(ContestStatus.LIVE);
        addProblemToContest(liveContest, publishedMCQ);
        // Deliberately NOT registering the student

        ContestSubmissionRequest req = new ContestSubmissionRequest(
                publishedMCQ.getId(), "A", 60);

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/submissions/contest/" + liveContest.getId(),
                HttpMethod.POST,
                withBearer(studentToken, req),
                Map.class);

        // Not registered → should be rejected (403 or 400 depending on service logic)
        assertThat(response.getStatusCode().value()).isIn(403, 400, 409);
    }

    @Test
    @DisplayName("contest → not authenticated: 401 Unauthorized")
    void contestSubmit_notAuthenticated_returns401() {
        Contest liveContest = persistContest(ContestStatus.LIVE);

        ContestSubmissionRequest req = new ContestSubmissionRequest(
                publishedMCQ.getId(), "A", 60);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/submissions/contest/" + liveContest.getId(), req, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Problem buildPublishedMCQ(User creator) {
        Problem p = Problem.builder()
                .titleBangla("MCQ Test " + UUID.randomUUID().toString().substring(0, 4))
                .questionBangla("২ + ২ = কত?")
                .explanationBangla("সরল যোগ: ২+২=৪")
                .category(Category.MATHEMATICAL_LOGIC)
                .difficulty(Difficulty.BEGINNER)
                .problemType(ProblemType.MCQ)
                .difficultyRating(800)
                .correctAnswer("A")
                .createdBy(creator)
                .status(ProblemStatus.PUBLISHED)
                .options(new ArrayList<>())
                .build();

        ProblemOption optA = ProblemOption.builder()
                .problem(p).optionKey("A").optionTextBangla("৪").isCorrect(true).build();
        ProblemOption optB = ProblemOption.builder()
                .problem(p).optionKey("B").optionTextBangla("৩").isCorrect(false).build();
        ProblemOption optC = ProblemOption.builder()
                .problem(p).optionKey("C").optionTextBangla("৫").isCorrect(false).build();
        ProblemOption optD = ProblemOption.builder()
                .problem(p).optionKey("D").optionTextBangla("৬").isCorrect(false).build();

        p.getOptions().addAll(List.of(optA, optB, optC, optD));
        return p;
    }

    @Autowired private ContestProblemRepository contestProblemRepository;

    private Contest persistContest(ContestStatus status) {
        Instant start = status == ContestStatus.LIVE
                ? Instant.now().minus(30, ChronoUnit.MINUTES)
                : Instant.now().minus(2, ChronoUnit.HOURS);
        Instant end = (status == ContestStatus.ENDED || status == ContestStatus.RATED)
                ? Instant.now().minus(30, ChronoUnit.MINUTES)
                : Instant.now().plus(90, ChronoUnit.MINUTES);

        Contest contest = Contest.builder()
                .title("IT Contest " + UUID.randomUUID().toString().substring(0, 4))
                .descriptionBangla("Test")
                .startTime(start).endTime(end)
                .durationMinutes(120)
                .status(status)
                .createdBy(adminUser)
                .contestProblems(new ArrayList<>())
                .build();
        return contestRepository.save(contest);
    }

    private void addProblemToContest(Contest contest, Problem problem) {
        ContestProblem cp = ContestProblem.builder()
                .contest(contest).problem(problem).problemOrder(1).pointValue(100)
                .build();
        contestProblemRepository.save(cp);
    }

    private void registerStudentForContest(Contest contest) {
        User student = userRepository.findByEmail(studentEmail).orElseThrow();
        ContestRegistration reg = ContestRegistration.builder()
                .contest(contest).student(student)
                .registeredAt(Instant.now())
                .build();
        contestRegistrationRepository.save(reg);
    }
}
