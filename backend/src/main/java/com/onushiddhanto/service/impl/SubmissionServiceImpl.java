package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.request.ContestSubmissionRequest;
import com.onushiddhanto.dto.request.PracticeSubmissionRequest;
import com.onushiddhanto.dto.response.RatingUpdateResponse;
import com.onushiddhanto.dto.response.SubmissionResponse;
import com.onushiddhanto.dto.response.SubmissionStatsResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.StudentProfile;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.ProblemType;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.ContestNotLiveException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.ContestProblemRepository;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.repository.ProblemRepository;
import com.onushiddhanto.repository.StudentProfileRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.RatingCalculationService;
import com.onushiddhanto.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CategoryRatingRepository categoryRatingRepository;
    private final RatingCalculationService ratingCalculationService;

    // ── Practice Submission ───────────────────────────────────────────────────

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "dashboard",       key = "#studentEmail"),
            @CacheEvict(value = "dashboard-stats", key = "#studentEmail")
    })
    public SubmissionResponse submitPractice(PracticeSubmissionRequest request, String studentEmail) {
        log.debug("Practice submission: student={}, problem={}", studentEmail, request.problemId());

        User student = findUserByEmail(studentEmail);
        Problem problem = findActiveProblem(request.problemId());

        Verdict verdict = evaluate(problem, request.submittedAnswer());
        int overallRating = student.getOverallRating();

        // Practice mode: overall rating snapshot is stored but never changed
        Submission submission = Submission.builder()
                .student(student)
                .problem(problem)
                .contest(null)
                .submittedAnswer(request.submittedAnswer())
                .verdict(verdict)
                .timeTakenSeconds(request.timeTakenSeconds())
                .ratingBefore(overallRating)
                .ratingAfter(overallRating)
                .ratingDelta(0)
                .isPractice(true)
                .build();

        Submission saved = submissionRepository.save(submission);

        // Update category sub-rating — this IS affected by practice submissions
        RatingUpdateResponse categoryUpdate =
                ratingCalculationService.updateCategoryRatingForPractice(saved, problem, student);

        // Keep aggregate profile stats up to date
        updateStudentProfile(student, verdict, request.timeTakenSeconds());

        log.info("Practice submission: id={} verdict={} student={} problem={}",
                saved.getId(), verdict, studentEmail, request.problemId());

        return toResponse(saved, problem, null, categoryUpdate);
    }

    // ── Contest Submission ────────────────────────────────────────────────────

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "dashboard",       key = "#studentEmail"),
            @CacheEvict(value = "dashboard-stats", key = "#studentEmail")
    })
    public SubmissionResponse submitContest(
            ContestSubmissionRequest request, UUID contestId, String studentEmail) {

        log.debug("Contest submission: student={}, contest={}, problem={}",
                studentEmail, contestId, request.problemId());

        User student = findUserByEmail(studentEmail);

        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", contestId));

        if (contest.getStatus() != ContestStatus.LIVE) {
            throw new ContestNotLiveException(
                    "কন্টেস্টটি এখন সক্রিয় নয়। শুধুমাত্র LIVE কন্টেস্টে submit করা যাবে।");
        }

        // Problem must be explicitly listed in this contest
        contestProblemRepository.findByContestIdAndProblemId(contestId, request.problemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "এই কন্টেস্টে এই সমস্যাটি নেই"));

        Problem problem = findActiveProblem(request.problemId());
        Verdict verdict = evaluate(problem, request.submittedAnswer());
        int overallRating = student.getOverallRating();

        // Rating columns hold a snapshot — actual delta is applied after contest ends
        Submission submission = Submission.builder()
                .student(student)
                .problem(problem)
                .contest(contest)
                .submittedAnswer(request.submittedAnswer())
                .verdict(verdict)
                .timeTakenSeconds(request.timeTakenSeconds())
                .ratingBefore(overallRating)
                .ratingAfter(overallRating)
                .ratingDelta(0)
                .isPractice(false)
                .build();

        Submission saved = submissionRepository.save(submission);

        updateStudentProfile(student, verdict,
                verdict == Verdict.CORRECT ? request.timeTakenSeconds() : 0);

        log.info("Contest submission: id={} verdict={} contest={} student={}",
                saved.getId(), verdict, contestId, studentEmail);

        // ratingUpdate is null — will be populated after contest ends
        return toResponse(saved, problem, contestId, null);
    }

    // ── Submission History ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<SubmissionResponse> getMySubmissions(String studentEmail, Pageable pageable) {
        User student = findUserByEmail(studentEmail);
        return submissionRepository
                .findByStudentIdOrderBySubmittedAtDesc(student.getId(), pageable)
                .map(s -> toResponse(
                        s,
                        s.getProblem(),
                        s.getContest() != null ? s.getContest().getId() : null,
                        null));
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionStatsResponse getMyStats(String studentEmail) {
        User student = findUserByEmail(studentEmail);
        UUID sid = student.getId();

        long total   = submissionRepository.countByStudentId(sid);
        long correct = submissionRepository.countByStudentIdAndVerdict(sid, Verdict.CORRECT);
        long wrong   = submissionRepository.countByStudentIdAndVerdict(sid, Verdict.WRONG);

        double accuracy = total > 0 ? Math.round((correct * 100.0 / total) * 100.0) / 100.0 : 0.0;

        int uniqueSolved = submissionRepository
                .findProblemIdsByStudentIdAndVerdict(sid, Verdict.CORRECT)
                .size();

        Integer avgTime = studentProfileRepository.findByStudentId(sid)
                .map(StudentProfile::getAvgSolveTimeSeconds)
                .orElse(null);

        Map<String, Integer> catRatings = categoryRatingRepository
                .findByStudentId(sid)
                .stream()
                .collect(Collectors.toMap(
                        cr -> cr.getCategory().name(),
                        CategoryRating::getRating));

        return new SubmissionStatsResponse(
                (int) total, (int) correct, (int) wrong,
                accuracy, uniqueSolved, avgTime,
                student.getOverallRating(), catRatings);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getSubmissionsForProblem(UUID problemId, String studentEmail) {
        User student = findUserByEmail(studentEmail);
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", problemId));

        return submissionRepository
                .findByStudentIdAndProblemIdOrderBySubmittedAtDesc(student.getId(), problemId)
                .stream()
                .map(s -> toResponse(
                        s, problem,
                        s.getContest() != null ? s.getContest().getId() : null,
                        null))
                .collect(Collectors.toList());
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Verdict evaluate(Problem problem, String submittedAnswer) {
        String normalised = problem.getProblemType() == ProblemType.SHORT_ANSWER
                ? submittedAnswer.trim().toLowerCase()
                : submittedAnswer.trim().toUpperCase();
        return normalised.equals(problem.getCorrectAnswer()) ? Verdict.CORRECT : Verdict.WRONG;
    }

    private void updateStudentProfile(User student, Verdict verdict, int solveTimeSecs) {
        StudentProfile profile = studentProfileRepository
                .findByStudentId(student.getId())
                .orElseGet(() -> StudentProfile.builder().student(student).build());

        profile.setTotalSubmissions(profile.getTotalSubmissions() + 1);

        if (verdict == Verdict.CORRECT) {
            int newSolved = profile.getTotalSolved() + 1;
            profile.setTotalSolved(newSolved);

            // Rolling average of correct-submission solve times
            if (solveTimeSecs > 0) {
                int prevAvg = profile.getAvgSolveTimeSeconds() != null
                        ? profile.getAvgSolveTimeSeconds()
                        : solveTimeSecs;
                int newAvg = ((prevAvg * (newSolved - 1)) + solveTimeSecs) / newSolved;
                profile.setAvgSolveTimeSeconds(newAvg);
            }
        }

        studentProfileRepository.save(profile);
    }

    private SubmissionResponse toResponse(
            Submission s, Problem problem, UUID contestId, RatingUpdateResponse ratingUpdate) {
        return SubmissionResponse.of(
                s.getId(),
                problem.getId(),
                problem.getTitleBangla(),
                contestId,
                s.getVerdict(),
                s.getSubmittedAnswer(),
                problem.getCorrectAnswer(),
                problem.getExplanationBangla(),
                s.getTimeTakenSeconds(),
                s.isPractice(),
                ratingUpdate,
                s.getSubmittedAt());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    private Problem findActiveProblem(UUID id) {
        return problemRepository.findById(id)
                .filter(Problem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));
    }
}
