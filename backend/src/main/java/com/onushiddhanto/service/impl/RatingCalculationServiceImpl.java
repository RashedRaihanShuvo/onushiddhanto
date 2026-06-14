package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.ContestRatingResultResponse;
import com.onushiddhanto.dto.response.ContestRatingResultResponse.ParticipantResult;
import com.onushiddhanto.dto.response.RatingUpdateResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.RatingHistory;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.InvalidProblemStateException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.ContestProblemRepository;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.repository.RatingHistoryRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.RatingCalculationService;
import com.onushiddhanto.util.RatingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implements both practice category-rating updates and the full contest
 * Codeforces-inspired rating calculation engine.
 *
 * <h2>Practice Rating (Category Sub-Rating)</h2>
 * <p>Each practice submission updates only the student's sub-rating for the
 * problem's category. Overall rating is unaffected by practice.</p>
 * <ul>
 *   <li>CORRECT: Elo delta against the problem's difficultyRating, minimum +5.</li>
 *   <li>WRONG: fixed −10 deduction (floor: 0).</li>
 * </ul>
 *
 * <h2>Contest Rating Algorithm</h2>
 *
 * <h3>Step 1 — Contest Score</h3>
 * <p>For each participant P and problem PR inside the contest:</p>
 * <pre>
 *   firstCorrect  = earliest CORRECT submission by P on PR (null if never solved)
 *   if firstCorrect exists:
 *     base        = PR.difficultyRating
 *     timeFrac    = firstCorrect.timeTakenSeconds / (contest.durationMinutes × 60)
 *     timeBonus   = max(0, (1 − timeFrac) × 200)      -- up to +200 for instant solve
 *     wrongCount  = WRONG submissions by P on PR BEFORE first correct
 *     penalty     = wrongCount × 50
 *     problemScore = max(0, base + timeBonus − penalty)
 *   else:
 *     problemScore = 0
 *   totalScore += problemScore
 * </pre>
 *
 * <h3>Step 2 — Ranking</h3>
 * <p>Participants are sorted by totalScore DESC. Ties are broken by the sum of
 * their correct-solve times ASC (fastest cumulative time wins).</p>
 *
 * <h3>Step 3 — Expected Rank ("seed")</h3>
 * <p>For each participant P, the seed is the number of contestants the rating
 * system expects to finish ahead of P, plus 1:</p>
 * <pre>
 *   seed(P) = 1 + Σ_{Q≠P} P(Q beats P)
 *   where P(Q beats P) = 1 / (1 + 10^((P.rating − Q.rating) / 400))
 * </pre>
 * <p>This is the standard Elo expected-rank formula. A high-rated student gets a
 * low seed (expected near rank 1); a newcomer gets a seed near N.</p>
 *
 * <h3>Step 4 — Rating Delta</h3>
 * <pre>
 *   rawDelta   = (seed − actualRank) × 400 / N
 *   // positive = performed better than expected → gain rating
 *   // negative = performed worse than expected → lose rating
 *
 *   if student.overallRating < 1000:          // fast-learning multiplier
 *     rawDelta × 1.5
 *
 *   finalDelta = clamp(rawDelta, −300, +300)
 *   newRating  = max(0, student.overallRating + finalDelta)
 * </pre>
 *
 * <h3>Step 5 — Persistence</h3>
 * <p>Ratings are written in a single transaction: User.overallRating is updated,
 * Submission rating columns are back-filled, and one RatingHistory row is appended
 * per participant. The operation is idempotent-guarded: if a RatingHistory row
 * already exists for this contest, the method throws rather than double-applying.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RatingCalculationServiceImpl implements RatingCalculationService {

    // Scales how aggressively the rating changes relative to rank difference.
    // With N=20 participants and a seed−actualRank difference of 10: 10 × 400/20 = 200.
    private static final int CONTEST_SCALE_FACTOR = 400;

    // Wrong submission penalty per attempt
    private static final int WRONG_PENALTY = 50;

    // Maximum time bonus awarded for the fastest possible solve (instant)
    private static final int MAX_TIME_BONUS = 200;

    // Floor below which a student's rating cannot drop
    private static final int RATING_FLOOR = 0;

    // Rating ceiling for the fast-learning multiplier (new/beginner students)
    private static final int FAST_LEARNING_THRESHOLD = 1000;
    private static final double FAST_LEARNING_MULTIPLIER = 1.5;

    // Maximum gain/loss per contest
    private static final int MAX_CONTEST_DELTA = 300;

    // Minimum category rating gain for a correct practice solve (prevents 0-gain for easy problems)
    private static final int MIN_PRACTICE_GAIN = 5;

    // Fixed deduction per wrong practice submission
    private static final int PRACTICE_WRONG_PENALTY = 10;

    private final SubmissionRepository submissionRepository;
    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final UserRepository userRepository;
    private final CategoryRatingRepository categoryRatingRepository;
    private final RatingHistoryRepository ratingHistoryRepository;

    // ── Practice Category Rating ──────────────────────────────────────────────

    @Override
    @Transactional
    public RatingUpdateResponse updateCategoryRatingForPractice(
            Submission submission, Problem problem, User student) {

        CategoryRating catRating = categoryRatingRepository
                .findByStudentIdAndCategory(student.getId(), problem.getCategory())
                .orElseGet(() -> CategoryRating.builder()
                        .student(student)
                        .category(problem.getCategory())
                        .rating(RatingUtil.DEFAULT_RATING)
                        .build());

        int before = catRating.getRating();
        int after;

        if (submission.getVerdict() == Verdict.CORRECT) {
            // Elo-style: reward is higher when solving above your rating band
            int eloDelta = RatingUtil.computeDelta(before, problem.getDifficultyRating(), true);
            int delta = Math.max(MIN_PRACTICE_GAIN, eloDelta);
            after = before + delta;
        } else {
            // Small fixed deduction for wrong attempts
            after = Math.max(RATING_FLOOR, before - PRACTICE_WRONG_PENALTY);
        }

        catRating.setRating(after);
        categoryRatingRepository.save(catRating);

        // Append an immutable audit row
        ratingHistoryRepository.save(RatingHistory.builder()
                .student(student)
                .submission(submission)
                .contest(null)
                .ratingBefore(before)
                .ratingAfter(after)
                .ratingDelta(after - before)
                .category(problem.getCategory())
                .changeReason("PRACTICE_SOLVE")
                .build());

        log.debug("Category rating updated: student={} category={} {} → {}",
                student.getId(), problem.getCategory(), before, after);

        return RatingUpdateResponse.forCategory(before, after, problem.getCategory());
    }

    // ── Contest Rating Calculation ────────────────────────────────────────────

    @Override
    @Transactional
    public ContestRatingResultResponse calculateContestRatings(UUID contestId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", contestId));

        // Idempotency guard — prevents double-applying on repeated calls
        if (ratingHistoryRepository.existsByContestIdAndCategoryIsNull(contestId)) {
            throw new InvalidProblemStateException(
                    "এই কন্টেস্টের rating ইতিমধ্যে calculate করা হয়েছে");
        }

        // Only ENDED or LIVE contests can have ratings calculated
        if (contest.getStatus() == ContestStatus.DRAFT
                || contest.getStatus() == ContestStatus.SCHEDULED) {
            throw new InvalidProblemStateException(
                    "কন্টেস্ট এখনো শুরু হয়নি। Rating calculate করা যাবে না।");
        }

        // All problems in this contest, ordered by position
        List<UUID> problemIds = contestProblemRepository
                .findByContestIdOrderByProblemOrderAsc(contestId)
                .stream()
                .map(cp -> cp.getProblem().getId())
                .collect(Collectors.toList());

        // All submissions in this contest — loaded once to avoid N+1 queries
        List<Submission> allSubmissions = submissionRepository.findByContestId(contestId);

        // Distinct participant IDs
        List<UUID> participantIds = submissionRepository
                .findDistinctParticipantIdsByContestId(contestId);

        if (participantIds.isEmpty()) {
            log.info("Contest {} has no participants — no ratings to calculate", contestId);
            return new ContestRatingResultResponse(
                    contestId, contest.getTitle(), 0, List.of());
        }

        // Load all participants in one query
        Map<UUID, User> participants = userRepository.findAllById(participantIds)
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // ── Step 1: Calculate each participant's contest score ────────────────

        List<ParticipantScore> scores = new ArrayList<>();

        for (UUID pid : participantIds) {
            User student = participants.get(pid);
            if (student == null) continue;

            double totalScore = 0.0;
            long totalSolveTimeSeconds = 0L;

            for (UUID problemId : problemIds) {
                // First correct submission on this problem by this student
                Submission firstCorrect = allSubmissions.stream()
                        .filter(s -> s.getStudent().getId().equals(pid)
                                && s.getProblem().getId().equals(problemId)
                                && s.getVerdict() == Verdict.CORRECT)
                        .min(Comparator.comparing(Submission::getSubmittedAt))
                        .orElse(null);

                if (firstCorrect != null) {
                    int difficultyRating = firstCorrect.getProblem().getDifficultyRating();
                    int contestDurationSecs = contest.getDurationMinutes() * 60;

                    // Time bonus: 0 = solved right at deadline, MAX_TIME_BONUS = solved instantly
                    double timeFraction = contestDurationSecs > 0
                            ? (double) firstCorrect.getTimeTakenSeconds() / contestDurationSecs
                            : 0.0;
                    double timeBonus = Math.max(0.0, (1.0 - timeFraction) * MAX_TIME_BONUS);

                    // Only count wrong submissions that happened before the correct one
                    long wrongBeforeCorrect = allSubmissions.stream()
                            .filter(s -> s.getStudent().getId().equals(pid)
                                    && s.getProblem().getId().equals(problemId)
                                    && s.getVerdict() == Verdict.WRONG
                                    && s.getSubmittedAt().isBefore(firstCorrect.getSubmittedAt()))
                            .count();

                    double penalty = wrongBeforeCorrect * WRONG_PENALTY;
                    double problemScore = Math.max(0.0, difficultyRating + timeBonus - penalty);

                    totalScore += problemScore;
                    totalSolveTimeSeconds += firstCorrect.getTimeTakenSeconds();
                }
            }

            scores.add(new ParticipantScore(student, totalScore, totalSolveTimeSeconds));
        }

        // ── Step 2: Rank participants ─────────────────────────────────────────
        // Primary sort: totalScore DESC  |  Tiebreaker: totalSolveTime ASC

        scores.sort(Comparator
                .comparingDouble(ParticipantScore::score).reversed()
                .thenComparingLong(ParticipantScore::totalSolveTimeSeconds));

        // Assign 1-based ranks (ties share the same rank)
        assignRanks(scores);

        int n = scores.size();

        // ── Step 3 & 4: Expected rank (seed) → rating delta ───────────────────

        List<ParticipantResult> results = new ArrayList<>();

        for (ParticipantScore ps : scores) {
            User student = ps.student();
            int currentRating = student.getOverallRating();

            // Seed = expected number of contestants ahead of this student + 1
            // P(Q beats P) = 1 / (1 + 10^((P.rating - Q.rating) / 400))
            double seed = 1.0;
            for (ParticipantScore other : scores) {
                if (other.student().getId().equals(student.getId())) continue;
                double pQBeatsP = 1.0 / (1.0 + Math.pow(10.0,
                        (double)(currentRating - other.student().getOverallRating()) / 400.0));
                seed += pQBeatsP;
            }

            int actualRank = ps.rank();

            // Raw delta: positive means performed better than expected
            double rawDelta = (seed - actualRank) * (double) CONTEST_SCALE_FACTOR / n;

            // Fast-learning boost for beginner students (rating < 1000)
            if (currentRating < FAST_LEARNING_THRESHOLD) {
                rawDelta *= FAST_LEARNING_MULTIPLIER;
            }

            // Clamp to [−MAX_CONTEST_DELTA, +MAX_CONTEST_DELTA]
            int delta = (int) Math.round(rawDelta);
            delta = Math.max(-MAX_CONTEST_DELTA, Math.min(MAX_CONTEST_DELTA, delta));

            int newRating = Math.max(RATING_FLOOR, currentRating + delta);

            results.add(new ParticipantResult(
                    student.getId(),
                    student.getName(),
                    ps.score(),
                    actualRank,
                    Math.round(seed * 100.0) / 100.0,
                    currentRating,
                    newRating,
                    delta));
        }

        // ── Step 5: Persist everything in bulk ────────────────────────────────

        for (ParticipantResult r : results) {
            User student = participants.get(r.userId());
            if (student == null) continue;

            // Update overall rating on the User entity
            student.setOverallRating(r.ratingAfter());
            userRepository.save(student);

            // Append immutable audit row
            ratingHistoryRepository.save(RatingHistory.builder()
                    .student(student)
                    .contest(contest)
                    .submission(null)
                    .ratingBefore(r.ratingBefore())
                    .ratingAfter(r.ratingAfter())
                    .ratingDelta(r.ratingDelta())
                    .category(null)   // null = overall rating
                    .changeReason("CONTEST_RESULT")
                    .build());

            // Back-fill ratingAfter and ratingDelta on contest submissions for this student
            // so historical data is consistent
            allSubmissions.stream()
                    .filter(s -> s.getStudent().getId().equals(r.userId()))
                    .forEach(s -> {
                        s.setRatingAfter(r.ratingAfter());
                        s.setRatingDelta(r.ratingDelta());
                        submissionRepository.save(s);
                    });
        }

        // Transition to RATED — final lifecycle state
        contest.setStatus(ContestStatus.RATED);
        contestRepository.save(contest);

        log.info("Contest {} rating calculation complete: {} participants processed",
                contestId, results.size());

        return new ContestRatingResultResponse(
                contestId, contest.getTitle(), results.size(),
                results.stream()
                        .sorted(Comparator.comparingInt(ParticipantResult::actualRank))
                        .collect(Collectors.toList()));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Assigns 1-based ranks to an already-sorted list. Participants with identical
     * scores and solve times receive the same rank; the next rank skips accordingly.
     */
    private void assignRanks(List<ParticipantScore> sorted) {
        for (int i = 0; i < sorted.size(); i++) {
            if (i == 0) {
                sorted.get(i).setRank(1);
            } else {
                ParticipantScore prev = sorted.get(i - 1);
                ParticipantScore curr = sorted.get(i);
                boolean tied = Double.compare(curr.score(), prev.score()) == 0
                        && curr.totalSolveTimeSeconds() == prev.totalSolveTimeSeconds();
                sorted.get(i).setRank(tied ? prev.rank() : i + 1);
            }
        }
    }

    // ── Internal value object (not exposed outside this class) ────────────────

    private static final class ParticipantScore {
        private final User student;
        private final double score;
        private final long totalSolveTimeSeconds;
        private int rank;

        ParticipantScore(User student, double score, long totalSolveTimeSeconds) {
            this.student = student;
            this.score = score;
            this.totalSolveTimeSeconds = totalSolveTimeSeconds;
        }

        User student()               { return student; }
        double score()               { return score; }
        long totalSolveTimeSeconds() { return totalSolveTimeSeconds; }
        int rank()                   { return rank; }
        void setRank(int rank)       { this.rank = rank; }
    }
}
