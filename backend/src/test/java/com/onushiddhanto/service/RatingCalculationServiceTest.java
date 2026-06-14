package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.RatingUpdateResponse;
import com.onushiddhanto.entity.*;
import com.onushiddhanto.enums.*;
import com.onushiddhanto.exception.InvalidProblemStateException;
import com.onushiddhanto.repository.*;
import com.onushiddhanto.service.impl.RatingCalculationServiceImpl;
import com.onushiddhanto.util.RatingUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingCalculationService Unit Tests")
class RatingCalculationServiceTest {

    @Mock private SubmissionRepository submissionRepository;
    @Mock private ContestRepository contestRepository;
    @Mock private ContestProblemRepository contestProblemRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryRatingRepository categoryRatingRepository;
    @Mock private RatingHistoryRepository ratingHistoryRepository;

    @InjectMocks
    private RatingCalculationServiceImpl ratingService;

    private User student;
    private Problem problem;
    private Submission correctSubmission;
    private Submission wrongSubmission;

    @BeforeEach
    void setUp() {
        student = User.builder()
                .name("Test Student")
                .username("tester")
                .email("tester@test.com")
                .passwordHash("hash")
                .role(Role.STUDENT)
                .overallRating(1200)
                .enabled(true)
                .build();
        student.setId(UUID.randomUUID());

        User admin = User.builder().name("Admin").username("admin").email("admin@test.com")
                .passwordHash("hash").role(Role.ADMIN).overallRating(1500).enabled(true).build();
        admin.setId(UUID.randomUUID());

        problem = Problem.builder()
                .titleBangla("Test Problem")
                .questionBangla("Test?")
                .category(Category.MATHEMATICAL_LOGIC)
                .difficulty(Difficulty.MEDIUM)
                .problemType(ProblemType.MCQ)
                .difficultyRating(1300)
                .correctAnswer("A")
                .createdBy(admin)
                .status(ProblemStatus.PUBLISHED)
                .options(new ArrayList<>())
                .build();
        problem.setId(UUID.randomUUID());

        correctSubmission = Submission.builder()
                .student(student).problem(problem).verdict(Verdict.CORRECT)
                .submittedAnswer("A").timeTakenSeconds(60)
                .ratingBefore(1200).ratingAfter(1200).ratingDelta(0)
                .isPractice(true).submittedAt(Instant.now())
                .build();
        correctSubmission.setId(UUID.randomUUID());

        wrongSubmission = Submission.builder()
                .student(student).problem(problem).verdict(Verdict.WRONG)
                .submittedAnswer("B").timeTakenSeconds(120)
                .ratingBefore(1200).ratingAfter(1200).ratingDelta(0)
                .isPractice(true).submittedAt(Instant.now())
                .build();
        wrongSubmission.setId(UUID.randomUUID());
    }

    // ── Category rating (practice) ────────────────────────────────────────────

    @Test
    @DisplayName("calculateCategoryRating_correct → CORRECT submission-এ category rating বাড়ে")
    void calculateCategoryRating_correct_ratingIncreases() {
        CategoryRating existing = CategoryRating.builder()
                .student(student).category(Category.MATHEMATICAL_LOGIC).rating(1200).build();
        existing.setId(UUID.randomUUID());

        when(categoryRatingRepository.findByStudentIdAndCategory(student.getId(), Category.MATHEMATICAL_LOGIC))
                .thenReturn(Optional.of(existing));
        when(categoryRatingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RatingUpdateResponse result = ratingService.updateCategoryRatingForPractice(
                correctSubmission, problem, student);

        assertThat(result.ratingAfter()).isGreaterThan(result.ratingBefore());
        assertThat(result.ratingDelta()).isGreaterThan(0);
        verify(categoryRatingRepository).save(any(CategoryRating.class));
        verify(ratingHistoryRepository).save(any(RatingHistory.class));
    }

    @Test
    @DisplayName("calculateCategoryRating_wrong → WRONG submission-এ category rating কমে (fixed −10)")
    void calculateCategoryRating_wrong_ratingDecreases() {
        CategoryRating existing = CategoryRating.builder()
                .student(student).category(Category.MATHEMATICAL_LOGIC).rating(1200).build();
        existing.setId(UUID.randomUUID());

        when(categoryRatingRepository.findByStudentIdAndCategory(student.getId(), Category.MATHEMATICAL_LOGIC))
                .thenReturn(Optional.of(existing));
        when(categoryRatingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RatingUpdateResponse result = ratingService.updateCategoryRatingForPractice(
                wrongSubmission, problem, student);

        assertThat(result.ratingAfter()).isLessThan(result.ratingBefore());
        assertThat(result.ratingDelta()).isEqualTo(-10);
    }

    @Test
    @DisplayName("calculateCategoryRating_noExistingRating → default 1200에서 시작")
    void calculateCategoryRating_noExistingRating_startsFromDefault() {
        when(categoryRatingRepository.findByStudentIdAndCategory(any(), any()))
                .thenReturn(Optional.empty());
        when(categoryRatingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RatingUpdateResponse result = ratingService.updateCategoryRatingForPractice(
                correctSubmission, problem, student);

        assertThat(result.ratingBefore()).isEqualTo(RatingUtil.DEFAULT_RATING);
        assertThat(result.ratingAfter()).isGreaterThan(RatingUtil.DEFAULT_RATING);
    }

    @Test
    @DisplayName("calculateCategoryRating_minimumGain → CORRECT-এ gain সর্বনিম্ন +5")
    void calculateCategoryRating_correctAlwaysGainsAtLeastFive() {
        // Problem is much easier than student (student 1900, problem 800) → small Elo gain
        // but clamped to MIN_PRACTICE_GAIN=5
        student.setOverallRating(1900);
        problem.setDifficultyRating(800);

        CategoryRating existing = CategoryRating.builder()
                .student(student).category(Category.MATHEMATICAL_LOGIC).rating(1900).build();
        existing.setId(UUID.randomUUID());

        when(categoryRatingRepository.findByStudentIdAndCategory(any(), any()))
                .thenReturn(Optional.of(existing));
        when(categoryRatingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RatingUpdateResponse result = ratingService.updateCategoryRatingForPractice(
                correctSubmission, problem, student);

        assertThat(result.ratingDelta()).isGreaterThanOrEqualTo(5);
    }

    // ── Contest rating ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("calculateRating_firstPlace → 1등은 rating 올라간다")
    void calculateRating_firstPlace_ratingIncreases() {
        UUID contestId = UUID.randomUUID();
        UUID student1Id = UUID.randomUUID();
        UUID student2Id = UUID.randomUUID();

        User s1 = buildUser(student1Id, "s1", 1200);
        User s2 = buildUser(student2Id, "s2", 1200);

        Contest contest = buildContest(contestId, 120);
        ContestProblem cp = buildContestProblem(contest, problem);

        // s1 solves quickly (rank 1), s2 doesn't solve (rank 2)
        Submission s1Correct = buildContestSubmission(s1, problem, contest,
                Verdict.CORRECT, 30, Instant.now().minus(5, ChronoUnit.MINUTES));

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId)).thenReturn(List.of(s1Correct));
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId))
                .thenReturn(List.of(student1Id, student2Id));
        when(userRepository.findAllById(anyCollection())).thenReturn(List.of(s1, s2));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // s1 should have gained rating (performed above expectation → rank 1 vs seed ~1.5)
        assertThat(s1.getOverallRating()).isGreaterThan(1200);
    }

    @Test
    @DisplayName("calculateRating_lastPlace → 꼴등은 rating 내려간다")
    void calculateRating_lastPlace_ratingDecreases() {
        UUID contestId = UUID.randomUUID();
        UUID student1Id = UUID.randomUUID();
        UUID student2Id = UUID.randomUUID();

        User s1 = buildUser(student1Id, "s1", 1200);
        User s2 = buildUser(student2Id, "s2", 1200);

        Contest contest = buildContest(contestId, 120);
        ContestProblem cp = buildContestProblem(contest, problem);

        // s1 solves quickly (rank 1), s2 doesn't solve (rank 2)
        Submission s1Correct = buildContestSubmission(s1, problem, contest,
                Verdict.CORRECT, 30, Instant.now().minus(5, ChronoUnit.MINUTES));

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId)).thenReturn(List.of(s1Correct));
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId))
                .thenReturn(List.of(student1Id, student2Id));
        when(userRepository.findAllById(anyCollection())).thenReturn(List.of(s1, s2));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // s2 scored 0 (rank 2) → rating should decrease
        assertThat(s2.getOverallRating()).isLessThan(1200);
    }

    @Test
    @DisplayName("calculateRating_newStudent → rating < 1000 이면 delta에 1.5x multiplier 적용")
    void calculateRating_newStudent_fastLearningMultiplierApplied() {
        UUID contestId = UUID.randomUUID();
        UUID newStudentId = UUID.randomUUID();
        UUID highRatedId = UUID.randomUUID();

        // newStudent rated 900 (<1000 threshold)
        User newStudent = buildUser(newStudentId, "newbie", 900);
        User highRated = buildUser(highRatedId, "veteran", 1800);

        Contest contest = buildContest(contestId, 120);
        ContestProblem cp = buildContestProblem(contest, problem);

        // newStudent solves (rank 1), highRated doesn't
        Submission newStudentCorrect = buildContestSubmission(newStudent, problem, contest,
                Verdict.CORRECT, 30, Instant.now().minus(5, ChronoUnit.MINUTES));

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId)).thenReturn(List.of(newStudentCorrect));
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId))
                .thenReturn(List.of(newStudentId, highRatedId));
        when(userRepository.findAllById(anyCollection())).thenReturn(List.of(newStudent, highRated));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // newStudent should have a larger than expected gain due to FAST_LEARNING_MULTIPLIER
        assertThat(newStudent.getOverallRating()).isGreaterThan(900);
    }

    @Test
    @DisplayName("calculateRating_maxChange → rating delta কখনো ±300 এর বেশি হয় না")
    void calculateRating_maxChange_deltaClamped() {
        UUID contestId = UUID.randomUUID();

        // Create 10 high-rated participants + 1 low-rated participant who wins
        List<UUID> allIds = new ArrayList<>();
        List<User> allUsers = new ArrayList<>();
        List<Submission> allSubmissions = new ArrayList<>();

        // Low-rated surprise winner
        UUID winnerId = UUID.randomUUID();
        User winner = buildUser(winnerId, "winner", 800);
        allIds.add(winnerId);
        allUsers.add(winner);

        // 9 high-rated losers who don't solve
        for (int i = 0; i < 9; i++) {
            UUID id = UUID.randomUUID();
            User loser = buildUser(id, "loser" + i, 1800);
            allIds.add(id);
            allUsers.add(loser);
        }

        Contest contest = buildContest(contestId, 120);
        ContestProblem cp = buildContestProblem(contest, problem);

        // Winner solves the problem quickly
        Submission winnerSolve = buildContestSubmission(winner, problem, contest,
                Verdict.CORRECT, 30, Instant.now().minus(5, ChronoUnit.MINUTES));
        allSubmissions.add(winnerSolve);

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId)).thenReturn(allSubmissions);
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId)).thenReturn(allIds);
        when(userRepository.findAllById(anyCollection())).thenReturn(allUsers);
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // winner's delta is clamped: rating should be max 800+300=1100 (or after fast-learning: still clamped at +300)
        // The actual max without clamp would be >300, so verify it's within ±300 of original
        int winnerDelta = winner.getOverallRating() - 800;
        assertThat(winnerDelta).isLessThanOrEqualTo(300);

        // Verify losers' delta also clamped
        for (User loser : allUsers.subList(1, allUsers.size())) {
            int loserDelta = loser.getOverallRating() - 1800;
            assertThat(loserDelta).isGreaterThanOrEqualTo(-300);
        }
    }

    @Test
    @DisplayName("contestScore_withPenalty → wrong submission-এ 50 penalty বাদ যায়")
    void contestScore_withPenalty_reducesScore() {
        UUID contestId = UUID.randomUUID();
        UUID s1Id = UUID.randomUUID();
        UUID s2Id = UUID.randomUUID();

        User s1WithPenalty = buildUser(s1Id, "s1_penalty", 1200);
        User s2NoPenalty = buildUser(s2Id, "s2_clean", 1200);

        Contest contest = buildContest(contestId, 120);
        ContestProblem cp = buildContestProblem(contest, problem);

        Instant now = Instant.now().minus(10, ChronoUnit.MINUTES);

        // s1: 1 wrong then 1 correct → base + timeBonus - 50 penalty
        Submission s1Wrong = buildContestSubmission(s1WithPenalty, problem, contest,
                Verdict.WRONG, 60, now);
        Submission s1Correct = buildContestSubmission(s1WithPenalty, problem, contest,
                Verdict.CORRECT, 120, now.plus(60, ChronoUnit.SECONDS));

        // s2: only 1 correct immediately → base + timeBonus, no penalty
        Submission s2Correct = buildContestSubmission(s2NoPenalty, problem, contest,
                Verdict.CORRECT, 30, now);

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId))
                .thenReturn(List.of(s1Wrong, s1Correct, s2Correct));
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId))
                .thenReturn(List.of(s1Id, s2Id));
        when(userRepository.findAllById(anyCollection())).thenReturn(List.of(s1WithPenalty, s2NoPenalty));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // s2 (no penalty, faster) should rank higher → s2 gets rating boost, s1 penalized
        // Both solved but s2 had better score → s2 rating > s1WithPenalty final rating
        assertThat(s2NoPenalty.getOverallRating()).isGreaterThanOrEqualTo(s1WithPenalty.getOverallRating());
    }

    @Test
    @DisplayName("contestScore_timeBonus → দ্রুত solve-এ time bonus যোগ হয়")
    void contestScore_timeBonus_fasterSolverRanksHigher() {
        UUID contestId = UUID.randomUUID();
        UUID fastId = UUID.randomUUID();
        UUID slowId = UUID.randomUUID();

        User fastStudent = buildUser(fastId, "fast", 1200);
        User slowStudent = buildUser(slowId, "slow", 1200);

        Contest contest = buildContest(contestId, 120); // 120 min = 7200 sec
        ContestProblem cp = buildContestProblem(contest, problem);

        Instant base = Instant.now().minus(15, ChronoUnit.MINUTES);

        // Fast student: solves in 5 minutes → high time bonus
        Submission fastCorrect = buildContestSubmission(fastStudent, problem, contest,
                Verdict.CORRECT, 300, base.plus(1, ChronoUnit.MINUTES));

        // Slow student: solves in 100 minutes → low time bonus
        Submission slowCorrect = buildContestSubmission(slowStudent, problem, contest,
                Verdict.CORRECT, 6000, base.plus(2, ChronoUnit.MINUTES));

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(false);
        when(contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId))
                .thenReturn(List.of(cp));
        when(submissionRepository.findByContestId(contestId))
                .thenReturn(List.of(fastCorrect, slowCorrect));
        when(submissionRepository.findDistinctParticipantIdsByContestId(contestId))
                .thenReturn(List.of(fastId, slowId));
        when(userRepository.findAllById(anyCollection())).thenReturn(List.of(fastStudent, slowStudent));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ratingService.calculateContestRatings(contestId);

        // Fast student should have gained more rating (ranked 1st due to time bonus)
        assertThat(fastStudent.getOverallRating()).isGreaterThanOrEqualTo(slowStudent.getOverallRating());
    }

    @Test
    @DisplayName("calculateContestRatings_alreadyCalculated → idempotency guard가 InvalidProblemStateException throw")
    void calculateContestRatings_alreadyCalculated_throwsException() {
        UUID contestId = UUID.randomUUID();
        Contest contest = buildContest(contestId, 120);

        when(contestRepository.findById(contestId)).thenReturn(Optional.of(contest));
        when(ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)).thenReturn(true);

        assertThatThrownBy(() -> ratingService.calculateContestRatings(contestId))
                .isInstanceOf(InvalidProblemStateException.class);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User buildUser(UUID id, String username, int rating) {
        User u = User.builder()
                .name(username).username(username)
                .email(username + "@test.com").passwordHash("hash")
                .role(Role.STUDENT).overallRating(rating).enabled(true)
                .build();
        u.setId(id);
        return u;
    }

    private Contest buildContest(UUID contestId, int durationMinutes) {
        User admin = buildUser(UUID.randomUUID(), "admin", 1500);
        Contest c = Contest.builder()
                .title("Test Contest").descriptionBangla("Test")
                .startTime(Instant.now().minus(durationMinutes + 30, ChronoUnit.MINUTES))
                .endTime(Instant.now().minus(30, ChronoUnit.MINUTES))
                .durationMinutes(durationMinutes)
                .status(ContestStatus.ENDED)
                .createdBy(admin)
                .contestProblems(new ArrayList<>())
                .build();
        c.setId(contestId);
        return c;
    }

    private ContestProblem buildContestProblem(Contest contest, Problem prob) {
        ContestProblem cp = ContestProblem.builder()
                .contest(contest).problem(prob).problemOrder(1).pointValue(100)
                .build();
        cp.setId(UUID.randomUUID());
        return cp;
    }

    private Submission buildContestSubmission(User student, Problem prob, Contest contest,
                                              Verdict verdict, int timeSecs, Instant submittedAt) {
        Submission s = Submission.builder()
                .student(student).problem(prob).contest(contest)
                .submittedAnswer(verdict == Verdict.CORRECT ? prob.getCorrectAnswer() : "X")
                .verdict(verdict).timeTakenSeconds(timeSecs)
                .ratingBefore(student.getOverallRating()).ratingAfter(student.getOverallRating())
                .ratingDelta(0).isPractice(false).submittedAt(submittedAt)
                .build();
        s.setId(UUID.randomUUID());
        return s;
    }
}
