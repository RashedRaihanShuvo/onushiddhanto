package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.request.AddProblemToContestRequest;
import com.onushiddhanto.dto.request.CreateContestRequest;
import com.onushiddhanto.dto.response.ContestDetailResponse;
import com.onushiddhanto.dto.response.ContestDetailResponse.ContestProblemInfo;
import com.onushiddhanto.dto.response.ContestParticipationStatusResponse;
import com.onushiddhanto.dto.response.ContestResponse;
import com.onushiddhanto.dto.response.ContestStatsResponse;
import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.entity.ContestProblem;
import com.onushiddhanto.entity.ContestRegistration;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.StudentProfile;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.ContestStateException;
import com.onushiddhanto.exception.DuplicateResourceException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.ContestProblemRepository;
import com.onushiddhanto.repository.ContestRegistrationRepository;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.repository.ProblemRepository;
import com.onushiddhanto.repository.StudentProfileRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.ContestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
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
public class ContestServiceImpl implements ContestService {

    private static final int REGISTRATION_CLOSE_MINUTES = 30;
    private static final int MAX_UPCOMING_DISPLAY = 10;

    /** Statuses visible to non-admin users. */
    private static final Set<ContestStatus> PUBLIC_STATUSES =
            EnumSet.of(ContestStatus.SCHEDULED, ContestStatus.LIVE,
                    ContestStatus.ENDED, ContestStatus.RATED);

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestRegistrationRepository registrationRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SubmissionRepository submissionRepository;

    // ── Admin: Create ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ContestResponse createContest(CreateContestRequest request, String adminEmail) {
        validateTimes(request.startTime(), request.endTime());

        User admin = findUserByEmail(adminEmail);
        int durationMinutes = (int) Duration.between(request.startTime(), request.endTime()).toMinutes();

        Contest contest = Contest.builder()
                .title(request.title())
                .descriptionBangla(request.descriptionBangla())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .durationMinutes(durationMinutes)
                .status(ContestStatus.DRAFT)
                .createdBy(admin)
                .build();

        Contest saved = contestRepository.save(contest);
        log.info("Contest created: id={} title='{}' by={}", saved.getId(), saved.getTitle(), adminEmail);
        return toResponse(saved, 0, 0L);
    }

    // ── Admin: Update ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ContestResponse updateContest(UUID contestId, CreateContestRequest request) {
        Contest contest = findContest(contestId);
        requireStatus(contest, "update", ContestStatus.DRAFT, ContestStatus.SCHEDULED);
        validateTimes(request.startTime(), request.endTime());

        contest.setTitle(request.title());
        contest.setDescriptionBangla(request.descriptionBangla());
        contest.setStartTime(request.startTime());
        contest.setEndTime(request.endTime());
        contest.setDurationMinutes((int) Duration.between(request.startTime(), request.endTime()).toMinutes());

        Contest saved = contestRepository.save(contest);
        long registrations = registrationRepository.countByContestId(contestId);
        int problemCount = contestProblemRepository.countByContestId(contestId);
        return toResponse(saved, problemCount, registrations);
    }

    // ── Admin: Add Problem ────────────────────────────────────────────────────

    @Override
    @Transactional
    public ContestDetailResponse addProblem(UUID contestId, AddProblemToContestRequest request) {
        Contest contest = findContest(contestId);
        requireStatus(contest, "সমস্যা যোগ", ContestStatus.DRAFT, ContestStatus.SCHEDULED);

        if (contestProblemRepository.existsByContestIdAndProblemId(contestId, request.problemId())) {
            throw new DuplicateResourceException(
                    "এই সমস্যাটি ইতিমধ্যে এই কন্টেস্টে আছে");
        }

        Problem problem = problemRepository.findById(request.problemId())
                .filter(p -> p.getStatus() == ProblemStatus.PUBLISHED && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "সক্রিয় ও প্রকাশিত সমস্যা পাওয়া যায়নি: " + request.problemId()));

        int nextOrder = contestProblemRepository.findMaxProblemOrderByContestId(contestId) + 1;

        ContestProblem cp = ContestProblem.builder()
                .contest(contest)
                .problem(problem)
                .problemOrder(nextOrder)
                .pointValue(request.effectivePointValue())
                .build();

        contestProblemRepository.save(cp);
        log.info("Problem {} added to contest {} at order {}", problem.getId(), contestId, nextOrder);

        return toDetailResponse(contest, true, null);
    }

    // ── Admin: Remove Problem ─────────────────────────────────────────────────

    @Override
    @Transactional
    public void removeProblem(UUID contestId, UUID problemId) {
        Contest contest = findContest(contestId);
        requireStatus(contest, "সমস্যা সরানো", ContestStatus.DRAFT, ContestStatus.SCHEDULED);

        ContestProblem cp = contestProblemRepository
                .findByContestIdAndProblemId(contestId, problemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "এই কন্টেস্টে এই সমস্যাটি নেই"));

        contestProblemRepository.delete(cp);
        log.info("Problem {} removed from contest {}", problemId, contestId);
    }

    // ── Admin: Schedule ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public ContestResponse scheduleContest(UUID contestId) {
        Contest contest = findContest(contestId);
        requireStatus(contest, "schedule", ContestStatus.DRAFT);

        if (contestProblemRepository.countByContestId(contestId) == 0) {
            throw new ContestStateException(
                    "কন্টেস্ট schedule করতে হলে অন্তত একটি সমস্যা যোগ করতে হবে");
        }
        if (!contest.getStartTime().isAfter(Instant.now())) {
            throw new ContestStateException(
                    "কন্টেস্টের শুরুর সময় ভবিষ্যতে হতে হবে");
        }

        contest.setStatus(ContestStatus.SCHEDULED);
        Contest saved = contestRepository.save(contest);
        log.info("Contest {} scheduled: startTime={}", contestId, contest.getStartTime());

        long registrations = registrationRepository.countByContestId(contestId);
        int problemCount = contestProblemRepository.countByContestId(contestId);
        return toResponse(saved, problemCount, registrations);
    }

    // ── Admin: Cancel ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ContestResponse cancelContest(UUID contestId) {
        Contest contest = findContest(contestId);
        requireStatus(contest, "cancel", ContestStatus.DRAFT, ContestStatus.SCHEDULED);

        contest.setStatus(ContestStatus.DRAFT);
        Contest saved = contestRepository.save(contest);
        log.info("Contest {} cancelled (reverted to DRAFT)", contestId);

        long registrations = registrationRepository.countByContestId(contestId);
        int problemCount = contestProblemRepository.countByContestId(contestId);
        return toResponse(saved, problemCount, registrations);
    }

    // ── Public: List ──────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ContestResponse> listContests(ContestStatus statusFilter, Pageable pageable) {
        Page<Contest> page;
        if (statusFilter != null) {
            page = contestRepository.findByStatus(statusFilter, pageable);
        } else {
            page = contestRepository.findByStatusIn(List.copyOf(PUBLIC_STATUSES), pageable);
        }
        return page.map(c -> {
            long reg = registrationRepository.countByContestId(c.getId());
            int prob = contestProblemRepository.countByContestId(c.getId());
            return toResponse(c, prob, reg);
        });
    }

    // ── Public: Detail ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ContestDetailResponse getContestDetail(UUID contestId, String currentUserEmail, boolean isAdmin) {
        Contest contest = findContest(contestId);

        if (!isAdmin && !PUBLIC_STATUSES.contains(contest.getStatus())) {
            throw new ResourceNotFoundException("Contest", contestId);
        }

        boolean registered = false;
        if (currentUserEmail != null) {
            User user = userRepository.findByEmail(currentUserEmail).orElse(null);
            if (user != null) {
                registered = registrationRepository.existsByContestIdAndStudentId(contestId, user.getId());
            }
        }

        boolean showProblems = isAdmin ||
                contest.getStatus() == ContestStatus.LIVE ||
                contest.getStatus() == ContestStatus.ENDED ||
                contest.getStatus() == ContestStatus.RATED;

        return toDetailResponse(contest, showProblems, registered ? Boolean.TRUE : Boolean.FALSE);
    }

    // ── Public: Problems ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ContestProblemInfo> getContestProblems(UUID contestId, boolean isAdmin) {
        Contest contest = findContest(contestId);

        boolean canSee = isAdmin ||
                contest.getStatus() == ContestStatus.LIVE ||
                contest.getStatus() == ContestStatus.ENDED ||
                contest.getStatus() == ContestStatus.RATED;

        if (!canSee) {
            throw new ContestStateException(
                    "কন্টেস্ট LIVE হলেই সমস্যাগুলো দেখা যাবে");
        }

        return contestProblemRepository
                .findByContestIdWithProblem(contestId)
                .stream()
                .map(ContestServiceImpl::toProblemInfo)
                .collect(Collectors.toList());
    }

    // ── Public: Upcoming ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ContestResponse> getUpcomingContests() {
        return contestRepository
                .findByStatusOrderByStartTimeAsc(ContestStatus.SCHEDULED)
                .stream()
                .limit(MAX_UPCOMING_DISPLAY)
                .map(c -> {
                    long reg = registrationRepository.countByContestId(c.getId());
                    int prob = contestProblemRepository.countByContestId(c.getId());
                    return toResponse(c, prob, reg);
                })
                .collect(Collectors.toList());
    }

    // ── Student: Register ─────────────────────────────────────────────────────

    @Override
    @Transactional
    public void registerForContest(UUID contestId, String studentEmail) {
        Contest contest = findContest(contestId);

        if (contest.getStatus() != ContestStatus.SCHEDULED) {
            throw new ContestStateException(
                    "শুধুমাত্র SCHEDULED কন্টেস্টে register করা যাবে");
        }

        Instant deadline = contest.getStartTime()
                .minus(Duration.ofMinutes(REGISTRATION_CLOSE_MINUTES));
        if (Instant.now().isAfter(deadline)) {
            throw new ContestStateException(
                    "কন্টেস্ট শুরুর " + REGISTRATION_CLOSE_MINUTES +
                            " মিনিট আগ পর্যন্ত register করা যায়");
        }

        User student = findUserByEmail(studentEmail);

        if (registrationRepository.existsByContestIdAndStudentId(contestId, student.getId())) {
            throw new DuplicateResourceException(
                    "আপনি ইতিমধ্যে এই কন্টেস্টে registered আছেন");
        }

        registrationRepository.save(ContestRegistration.builder()
                .contest(contest)
                .student(student)
                .registeredAt(Instant.now())
                .build());

        // Increment aggregate counter on student profile
        StudentProfile profile = studentProfileRepository
                .findByStudentId(student.getId())
                .orElseGet(() -> StudentProfile.builder().student(student).build());
        profile.setContestsParticipated(profile.getContestsParticipated() + 1);
        studentProfileRepository.save(profile);

        log.info("Student {} registered for contest {}", studentEmail, contestId);
    }

    // ── Student: My Status ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ContestParticipationStatusResponse getMyStatus(UUID contestId, String studentEmail) {
        Contest contest = findContest(contestId);
        User student = findUserByEmail(studentEmail);

        ContestRegistration reg = registrationRepository
                .findByContestIdAndStudentId(contestId, student.getId())
                .orElse(null);

        boolean registered = reg != null;
        int solveCount = 0;
        int totalScore = 0;

        if (registered && (contest.getStatus() == ContestStatus.LIVE ||
                contest.getStatus() == ContestStatus.ENDED ||
                contest.getStatus() == ContestStatus.RATED)) {

            List<Submission> mySubmissions = submissionRepository
                    .findByContestIdWithDetails(contestId)
                    .stream()
                    .filter(s -> s.getStudent().getId().equals(student.getId()))
                    .collect(Collectors.toList());

            List<ContestProblem> problems =
                    contestProblemRepository.findByContestIdWithProblem(contestId);

            for (ContestProblem cp : problems) {
                UUID pid = cp.getProblem().getId();
                Submission first = mySubmissions.stream()
                        .filter(s -> s.getProblem().getId().equals(pid)
                                && s.getVerdict() == Verdict.CORRECT)
                        .min(Comparator.comparing(Submission::getSubmittedAt))
                        .orElse(null);

                if (first != null) {
                    solveCount++;
                    long wrong = mySubmissions.stream()
                            .filter(s -> s.getProblem().getId().equals(pid)
                                    && s.getVerdict() == Verdict.WRONG
                                    && s.getSubmittedAt().isBefore(first.getSubmittedAt()))
                            .count();

                    int contestDurationSecs = contest.getDurationMinutes() * 60;
                    double timeFraction = contestDurationSecs > 0
                            ? (double) first.getTimeTakenSeconds() / contestDurationSecs : 0.0;
                    int timeBonus = (int) Math.max(0.0, (1.0 - timeFraction) * 200);
                    int penalty = (int) (wrong * 50);

                    totalScore += Math.max(0, cp.getPointValue() + timeBonus - penalty);
                }
            }
        }

        return new ContestParticipationStatusResponse(
                contest.getId(),
                contest.getTitle(),
                contest.getStatus(),
                registered,
                reg != null ? reg.getRegisteredAt() : null,
                solveCount,
                totalScore);
    }

    // ── Stats ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ContestStatsResponse getContestStats(UUID contestId) {
        Contest contest = findContest(contestId);

        if (contest.getStatus() == ContestStatus.DRAFT ||
                contest.getStatus() == ContestStatus.SCHEDULED) {
            throw new ContestStateException(
                    "কন্টেস্ট শুরুর পরে stats দেখা যাবে");
        }

        List<ContestProblem> problems =
                contestProblemRepository.findByContestIdWithProblem(contestId);
        List<Submission> allSubmissions =
                submissionRepository.findByContestIdWithDetails(contestId);

        long totalRegistered = registrationRepository.countByContestId(contestId);
        long totalParticipants = allSubmissions.stream()
                .map(s -> s.getStudent().getId())
                .distinct()
                .count();

        Map<Integer, Long> solvesPerProblem = problems.stream()
                .collect(Collectors.toMap(
                        ContestProblem::getProblemOrder,
                        cp -> allSubmissions.stream()
                                .filter(s -> s.getProblem().getId().equals(cp.getProblem().getId())
                                        && s.getVerdict() == Verdict.CORRECT)
                                .map(s -> s.getStudent().getId())
                                .distinct()
                                .count()
                ));

        return new ContestStatsResponse(
                contest.getId(),
                contest.getTitle(),
                contest.getStartTime(),
                contest.getEndTime(),
                contest.getDurationMinutes(),
                totalRegistered,
                (int) totalParticipants,
                problems.size(),
                allSubmissions.size(),
                solvesPerProblem);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Contest findContest(UUID id) {
        return contestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", id));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    private void requireStatus(Contest contest, String operation, ContestStatus... allowed) {
        for (ContestStatus s : allowed) {
            if (contest.getStatus() == s) return;
        }
        throw new ContestStateException(
                "'" + operation + "' অপারেশনটি এই মুহূর্তে সম্ভব নয়। " +
                        "বর্তমান স্থিতি: " + contest.getStatus());
    }

    private void validateTimes(Instant startTime, Instant endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new ContestStateException(
                    "কন্টেস্টের শেষ সময় শুরুর সময়ের পরে হতে হবে");
        }
    }

    private ContestResponse toResponse(Contest c, int problemCount, long registrations) {
        return new ContestResponse(
                c.getId(),
                c.getTitle(),
                c.getDescriptionBangla(),
                c.getStartTime(),
                c.getEndTime(),
                c.getDurationMinutes(),
                c.getStatus(),
                problemCount,
                registrations,
                c.getCreatedAt());
    }

    private ContestDetailResponse toDetailResponse(Contest contest, boolean showProblems,
                                                   Boolean registered) {
        List<ContestProblemInfo> problemInfos = null;
        if (showProblems) {
            problemInfos = contestProblemRepository
                    .findByContestIdWithProblem(contest.getId())
                    .stream()
                    .map(ContestServiceImpl::toProblemInfo)
                    .collect(Collectors.toList());
        }

        long registrations = registrationRepository.countByContestId(contest.getId());

        return new ContestDetailResponse(
                contest.getId(),
                contest.getTitle(),
                contest.getDescriptionBangla(),
                contest.getStartTime(),
                contest.getEndTime(),
                contest.getDurationMinutes(),
                contest.getStatus(),
                registrations,
                Boolean.TRUE.equals(registered),
                problemInfos,
                contest.getCreatedAt());
    }

    private static ContestProblemInfo toProblemInfo(ContestProblem cp) {
        Problem p = cp.getProblem();
        return new ContestProblemInfo(
                p.getId(),
                p.getTitleBangla(),
                p.getCategory().name(),
                p.getDifficulty().name(),
                cp.getProblemOrder(),
                cp.getPointValue(),
                p.getDifficultyRating());
    }
}
