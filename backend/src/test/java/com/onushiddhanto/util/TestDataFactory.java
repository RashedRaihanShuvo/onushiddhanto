package com.onushiddhanto.util;

import com.onushiddhanto.entity.*;
import com.onushiddhanto.enums.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Factory for creating test entity instances with sensible defaults.
 * Entities created here have no persisted ID — callers that need
 * persistence must save them via the relevant repository.
 */
public final class TestDataFactory {

    private TestDataFactory() {}

    public static User createStudent() {
        return User.builder()
                .name("Test Student")
                .username("test_student_" + UUID.randomUUID().toString().substring(0, 6))
                .email("student_" + UUID.randomUUID().toString().substring(0, 6) + "@test.com")
                .passwordHash("$2a$12$placeholder")
                .role(Role.STUDENT)
                .overallRating(User.DEFAULT_RATING)
                .enabled(true)
                .build();
    }

    public static User createStudent(String email, String username, String passwordHash) {
        return User.builder()
                .name("Test Student")
                .username(username)
                .email(email)
                .passwordHash(passwordHash)
                .role(Role.STUDENT)
                .overallRating(User.DEFAULT_RATING)
                .enabled(true)
                .build();
    }

    public static User createAdmin() {
        return User.builder()
                .name("Test Admin")
                .username("test_admin_" + UUID.randomUUID().toString().substring(0, 6))
                .email("admin_" + UUID.randomUUID().toString().substring(0, 6) + "@test.com")
                .passwordHash("$2a$12$placeholder")
                .role(Role.ADMIN)
                .overallRating(1500)
                .enabled(true)
                .build();
    }

    public static User createAdmin(String email, String username, String passwordHash) {
        return User.builder()
                .name("Test Admin")
                .username(username)
                .email(email)
                .passwordHash(passwordHash)
                .role(Role.ADMIN)
                .overallRating(1500)
                .enabled(true)
                .build();
    }

    /** Creates a published MCQ problem with correct answer "A". */
    public static Problem createMCQProblem(User creator) {
        Problem problem = Problem.builder()
                .titleBangla("পরীক্ষার প্রশ্ন " + UUID.randomUUID().toString().substring(0, 4))
                .questionBangla("২ + ২ = কত?")
                .explanationBangla("সরল যোগের ফলাফল হলো ৪")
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
                .problem(problem)
                .optionKey("A")
                .optionTextBangla("৪")
                .isCorrect(true)
                .build();
        ProblemOption optB = ProblemOption.builder()
                .problem(problem)
                .optionKey("B")
                .optionTextBangla("৩")
                .isCorrect(false)
                .build();
        ProblemOption optC = ProblemOption.builder()
                .problem(problem)
                .optionKey("C")
                .optionTextBangla("৫")
                .isCorrect(false)
                .build();
        ProblemOption optD = ProblemOption.builder()
                .problem(problem)
                .optionKey("D")
                .optionTextBangla("৬")
                .isCorrect(false)
                .build();

        problem.getOptions().add(optA);
        problem.getOptions().add(optB);
        problem.getOptions().add(optC);
        problem.getOptions().add(optD);

        return problem;
    }

    /** Creates a contest with given status. startTime is 1h ago, endTime is 1h from now. */
    public static Contest createContest(User creator, ContestStatus status) {
        Instant start = status == ContestStatus.DRAFT || status == ContestStatus.SCHEDULED
                ? Instant.now().plus(1, ChronoUnit.HOURS)
                : Instant.now().minus(2, ChronoUnit.HOURS);
        Instant end = status == ContestStatus.ENDED || status == ContestStatus.RATED
                ? Instant.now().minus(1, ChronoUnit.HOURS)
                : Instant.now().plus(1, ChronoUnit.HOURS);
        int durationMinutes = (int) ChronoUnit.MINUTES.between(start, end);

        return Contest.builder()
                .title("Test Contest " + UUID.randomUUID().toString().substring(0, 4))
                .descriptionBangla("পরীক্ষামূলক প্রতিযোগিতা")
                .startTime(start)
                .endTime(end)
                .durationMinutes(Math.abs(durationMinutes))
                .status(status)
                .createdBy(creator)
                .contestProblems(new ArrayList<>())
                .build();
    }

    /** Creates a Submission without persisting it. */
    public static Submission createSubmission(User student, Problem problem, Contest contest,
                                              Verdict verdict, int timeTakenSeconds) {
        return Submission.builder()
                .student(student)
                .problem(problem)
                .contest(contest)
                .submittedAnswer(verdict == Verdict.CORRECT ? problem.getCorrectAnswer() : "X")
                .verdict(verdict)
                .timeTakenSeconds(timeTakenSeconds)
                .ratingBefore(student.getOverallRating())
                .ratingAfter(student.getOverallRating())
                .ratingDelta(0)
                .isPractice(contest == null)
                .submittedAt(Instant.now())
                .build();
    }

    /** Creates a RefreshToken that is valid (not revoked, expires in 1 hour). */
    public static RefreshToken createValidRefreshToken(User user) {
        return RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .revoked(false)
                .build();
    }

    /** Creates a RefreshToken that is expired. */
    public static RefreshToken createExpiredRefreshToken(User user) {
        return RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .revoked(false)
                .build();
    }

    /** Creates a CategoryRating for a student. */
    public static CategoryRating createCategoryRating(User student, Category category, int rating) {
        return CategoryRating.builder()
                .student(student)
                .category(category)
                .rating(rating)
                .build();
    }
}
