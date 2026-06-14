package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.LeaderboardResponse;
import com.onushiddhanto.dto.response.LeaderboardResponse.LeaderboardEntry;
import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.entity.ContestProblem;
import com.onushiddhanto.entity.ContestRegistration;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.ContestStateException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.ContestProblemRepository;
import com.onushiddhanto.repository.ContestRegistrationRepository;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private static final int MAX_TIME_BONUS = 200;
    private static final int WRONG_PENALTY = 50;

    /** Leaderboard is available once the contest starts. */
    private static final Set<ContestStatus> VISIBLE_STATUSES =
            EnumSet.of(ContestStatus.LIVE, ContestStatus.ENDED, ContestStatus.RATED);

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestRegistrationRepository registrationRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional(readOnly = true)
    public LeaderboardResponse getLeaderboard(UUID contestId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", contestId));

        if (!VISIBLE_STATUSES.contains(contest.getStatus())) {
            throw new ContestStateException(
                    "কন্টেস্ট LIVE হলেই leaderboard দেখা যাবে");
        }

        // ── Query 1: All registered participants (with student info eager-loaded) ──
        List<ContestRegistration> registrations =
                registrationRepository.findByContestIdWithStudent(contestId);

        if (registrations.isEmpty()) {
            return new LeaderboardResponse(
                    contestId, contest.getTitle(), contest.getStatus(),
                    0, Instant.now(), List.of());
        }

        // ── Query 2: All contest problems (with Problem eager-loaded) ──────────
        List<ContestProblem> problems =
                contestProblemRepository.findByContestIdWithProblem(contestId);

        // ── Query 3: All submissions for the contest (student + problem eager) ─
        List<Submission> allSubmissions =
                submissionRepository.findByContestIdWithDetails(contestId);

        // Group submissions by studentId for O(1) lookup per participant
        Map<UUID, List<Submission>> submissionsByStudent = allSubmissions.stream()
                .collect(Collectors.groupingBy(s -> s.getStudent().getId()));

        int contestDurationSecs = contest.getDurationMinutes() * 60;

        // ── Compute score for each registered participant ─────────────────────
        List<ParticipantResult> results = new ArrayList<>(registrations.size());

        for (ContestRegistration reg : registrations) {
            UUID studentId = reg.getStudent().getId();
            List<Submission> mySubmissions = submissionsByStudent
                    .getOrDefault(studentId, List.of());

            // Group this student's submissions by problemId
            Map<UUID, List<Submission>> byProblem = mySubmissions.stream()
                    .collect(Collectors.groupingBy(s -> s.getProblem().getId()));

            int totalScore = 0;
            int solveCount = 0;
            Instant lastSolveTime = null;

            for (ContestProblem cp : problems) {
                UUID problemId = cp.getProblem().getId();
                List<Submission> forProblem = byProblem.getOrDefault(problemId, List.of());

                // Find the first (earliest) correct submission
                Submission firstCorrect = forProblem.stream()
                        .filter(s -> s.getVerdict() == Verdict.CORRECT)
                        .min(Comparator.comparing(Submission::getSubmittedAt))
                        .orElse(null);

                if (firstCorrect == null) continue;

                // Wrong attempts strictly before the first correct solve
                long wrongBefore = forProblem.stream()
                        .filter(s -> s.getVerdict() == Verdict.WRONG
                                && s.getSubmittedAt().isBefore(firstCorrect.getSubmittedAt()))
                        .count();

                double timeFraction = contestDurationSecs > 0
                        ? (double) firstCorrect.getTimeTakenSeconds() / contestDurationSecs
                        : 0.0;
                int timeBonus = (int) Math.max(0.0, (1.0 - timeFraction) * MAX_TIME_BONUS);
                int penalty = (int) (wrongBefore * WRONG_PENALTY);
                int problemScore = Math.max(0, cp.getPointValue() + timeBonus - penalty);

                totalScore += problemScore;
                solveCount++;

                if (lastSolveTime == null || firstCorrect.getSubmittedAt().isAfter(lastSolveTime)) {
                    lastSolveTime = firstCorrect.getSubmittedAt();
                }
            }

            results.add(new ParticipantResult(
                    studentId,
                    reg.getStudent().getName(),
                    totalScore,
                    solveCount,
                    lastSolveTime));
        }

        // ── Sort: score DESC, then lastSolveTime ASC (earlier = better) ────────
        results.sort(Comparator
                .comparingInt(ParticipantResult::totalScore).reversed()
                .thenComparing(Comparator.comparing(
                        ParticipantResult::lastSolveTime,
                        Comparator.nullsLast(Comparator.naturalOrder()))));

        // ── Assign 1-based ranks (tied entries share the same rank) ────────────
        List<LeaderboardEntry> entries = new ArrayList<>(results.size());
        for (int i = 0; i < results.size(); i++) {
            ParticipantResult curr = results.get(i);
            int rank;
            if (i == 0) {
                rank = 1;
            } else {
                ParticipantResult prev = results.get(i - 1);
                boolean tied = curr.totalScore() == prev.totalScore()
                        && isSameTime(curr.lastSolveTime(), prev.lastSolveTime());
                rank = tied ? entries.get(i - 1).rank() : i + 1;
            }
            entries.add(new LeaderboardEntry(
                    rank,
                    curr.studentId(),
                    curr.studentName(),
                    curr.totalScore(),
                    curr.solveCount(),
                    curr.lastSolveTime()));
        }

        log.debug("Leaderboard computed for contest {}: {} participants", contestId, entries.size());

        return new LeaderboardResponse(
                contestId,
                contest.getTitle(),
                contest.getStatus(),
                entries.size(),
                Instant.now(),
                entries);
    }

    private static boolean isSameTime(Instant a, Instant b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    /** Internal value object — not exposed outside this class. */
    private record ParticipantResult(
            UUID studentId,
            String studentName,
            int totalScore,
            int solveCount,
            Instant lastSolveTime
    ) {}
}
