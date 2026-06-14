package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.request.CreateProblemRequest;
import com.onushiddhanto.dto.request.UpdateProblemRequest;
import com.onushiddhanto.dto.response.ProblemAdminOptionResponse;
import com.onushiddhanto.dto.response.ProblemDetailResponse;
import com.onushiddhanto.dto.response.ProblemOptionResponse;
import com.onushiddhanto.dto.response.ProblemResponse;
import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.ProblemOption;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.InvalidProblemStateException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.ProblemRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.ProblemService;
import com.onushiddhanto.specification.ProblemSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemServiceImpl implements ProblemService {

    private static final Set<String> VALID_MCQ_KEYS = Set.of("A", "B", "C", "D");
    private static final int RANDOM_CANDIDATE_POOL = 30;
    private static final int RATING_WINDOW = 200;

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    // ── Create ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProblemDetailResponse createProblem(CreateProblemRequest request, String creatorEmail) {
        log.debug("Creating problem '{}' by {}", request.titleBangla(), creatorEmail);

        User creator = findUserByEmail(creatorEmail);
        validateProblemConstraints(request.problemType(), request.correctAnswer(), request.options());

        Problem problem = Problem.builder()
                .titleBangla(request.titleBangla())
                .questionBangla(request.questionBangla())
                .explanationBangla(request.explanationBangla())
                .category(request.category())
                .difficulty(request.difficulty())
                .problemType(request.problemType())
                .difficultyRating(request.difficultyRating())
                .correctAnswer(normaliseAnswer(request.problemType(), request.correctAnswer()))
                .createdBy(creator)
                .status(ProblemStatus.DRAFT)
                .build();

        if (request.problemType() == ProblemType.MCQ && request.options() != null) {
            List<ProblemOption> opts = buildOptions(request.options(), problem,
                    problem.getCorrectAnswer());
            problem.getOptions().addAll(opts);
        }

        Problem saved = problemRepository.save(problem);
        log.info("Problem created id={} status=DRAFT by={}", saved.getId(), creatorEmail);
        return toDetail(saved);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProblemDetailResponse updateProblem(UUID id, UpdateProblemRequest request, String editorEmail) {
        log.debug("Updating problem={} by={}", id, editorEmail);

        Problem problem = findActiveProblem(id);
        User editor = findUserByEmail(editorEmail);
        assertCanEdit(problem, editor);

        if (request.titleBangla() != null)     problem.setTitleBangla(request.titleBangla());
        if (request.questionBangla() != null)  problem.setQuestionBangla(request.questionBangla());
        if (request.explanationBangla() != null) problem.setExplanationBangla(request.explanationBangla());
        if (request.category() != null)        problem.setCategory(request.category());
        if (request.difficulty() != null)      problem.setDifficulty(request.difficulty());
        if (request.problemType() != null)     problem.setProblemType(request.problemType());
        if (request.difficultyRating() != null) problem.setDifficultyRating(request.difficultyRating());
        if (request.correctAnswer() != null) {
            problem.setCorrectAnswer(normaliseAnswer(problem.getProblemType(), request.correctAnswer()));
        }

        if (request.options() != null) {
            validateProblemConstraints(problem.getProblemType(), problem.getCorrectAnswer(), request.options());
            problem.getOptions().clear();
            if (problem.getProblemType() == ProblemType.MCQ) {
                problem.getOptions().addAll(buildOptions(request.options(), problem, problem.getCorrectAnswer()));
            }
        }

        Problem saved = problemRepository.save(problem);
        log.info("Problem updated id={} by={}", id, editorEmail);
        return toDetail(saved);
    }

    // ── Delete (soft) ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteProblem(UUID id, String editorEmail) {
        log.debug("Soft-deleting problem={} by={}", id, editorEmail);

        Problem problem = findActiveProblem(id);
        User editor = findUserByEmail(editorEmail);
        assertCanEdit(problem, editor);

        problem.setActive(false);
        problemRepository.save(problem);
        log.info("Problem soft-deleted id={} by={}", id, editorEmail);
    }

    // ── Publish ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProblemDetailResponse publishProblem(UUID id) {
        log.debug("Publishing problem={}", id);

        Problem problem = problemRepository.findById(id)
                .filter(Problem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));

        if (problem.getStatus() == ProblemStatus.PUBLISHED) {
            throw new InvalidProblemStateException("এই সমস্যাটি ইতিমধ্যে প্রকাশিত হয়েছে");
        }

        problem.setStatus(ProblemStatus.PUBLISHED);
        Problem saved = problemRepository.save(problem);
        log.info("Problem published id={}", id);
        return toDetail(saved);
    }

    // ── List ──────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProblemSummaryResponse> listProblems(
            Category category,
            Difficulty difficulty,
            ProblemType problemType,
            ProblemStatus statusFilter,
            Pageable pageable,
            String currentUserEmail,
            boolean privilegedView
    ) {
        // Non-privileged callers always see only PUBLISHED + active problems
        ProblemStatus effectiveStatus = privilegedView ? statusFilter : ProblemStatus.PUBLISHED;
        boolean activeOnly = !privilegedView;

        Specification<Problem> spec = ProblemSpecification.withFilters(
                category, difficulty, problemType, effectiveStatus, activeOnly);

        Page<Problem> page = problemRepository.findAll(spec, pageable);

        Set<UUID> solvedIds = resolveSolvedIds(currentUserEmail);

        return page.map(p -> toSummary(p, solvedIds));
    }

    // ── Single problem (student view) ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProblemResponse getProblemForUser(UUID id, String currentUserEmail) {
        Problem problem = problemRepository.findById(id)
                .filter(p -> p.isActive() && p.getStatus() == ProblemStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));

        boolean solved = false;
        if (currentUserEmail != null) {
            solved = userRepository.findByEmail(currentUserEmail)
                    .map(u -> submissionRepository.existsByStudentIdAndProblemIdAndVerdict(
                            u.getId(), id, Verdict.CORRECT))
                    .orElse(false);
        }

        return toResponse(problem, solved);
    }

    // ── Single problem (admin/setter view) ────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemForAdmin(UUID id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));
        return toDetail(problem);
    }

    // ── Random problem ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProblemResponse getRandomProblem(String studentEmail) {
        User student = findUserByEmail(studentEmail);
        int rating = student.getOverallRating();
        int minR = Math.max(800, rating - RATING_WINDOW);
        int maxR = Math.min(3500, rating + RATING_WINDOW);

        List<UUID> solvedIds = submissionRepository.findProblemIdsByStudentIdAndVerdict(
                student.getId(), Verdict.CORRECT);

        Pageable pool = PageRequest.of(0, RANDOM_CANDIDATE_POOL);

        List<Problem> candidates = solvedIds.isEmpty()
                ? problemRepository.findEligibleInRange(ProblemStatus.PUBLISHED, minR, maxR, pool)
                : problemRepository.findEligibleExcluding(ProblemStatus.PUBLISHED, minR, maxR, solvedIds, pool);

        // Widen to full rating range when the ±200 window yields nothing
        if (candidates.isEmpty()) {
            candidates = problemRepository.findEligibleInRange(ProblemStatus.PUBLISHED, 800, 3500, pool);
        }
        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException("কোনো PUBLISHED সমস্যা পাওয়া যায়নি");
        }

        Collections.shuffle(candidates);
        Problem chosen = candidates.get(0);
        boolean alreadySolved = solvedIds.contains(chosen.getId());
        return toResponse(chosen, alreadySolved);
    }

    // ── Mapping helpers ───────────────────────────────────────────────────────

    ProblemSummaryResponse toSummary(Problem p, Set<UUID> solvedIds) {
        return new ProblemSummaryResponse(
                p.getId(),
                p.getTitleBangla(),
                p.getCategory(),
                p.getDifficulty(),
                p.getProblemType(),
                p.getDifficultyRating(),
                p.getStatus(),
                solvedIds.contains(p.getId())
        );
    }

    ProblemResponse toResponse(Problem p, boolean solved) {
        List<ProblemOptionResponse> options = p.getOptions().stream()
                .map(o -> new ProblemOptionResponse(o.getOptionKey(), o.getOptionTextBangla()))
                .collect(Collectors.toList());
        return new ProblemResponse(
                p.getId(),
                p.getTitleBangla(),
                p.getQuestionBangla(),
                p.getExplanationBangla(),
                p.getCategory(),
                p.getDifficulty(),
                p.getProblemType(),
                p.getDifficultyRating(),
                options,
                solved,
                p.getCreatedAt()
        );
    }

    ProblemDetailResponse toDetail(Problem p) {
        List<ProblemAdminOptionResponse> options = p.getOptions().stream()
                .map(o -> new ProblemAdminOptionResponse(o.getOptionKey(), o.getOptionTextBangla(), o.isCorrect()))
                .collect(Collectors.toList());
        return new ProblemDetailResponse(
                p.getId(),
                p.getTitleBangla(),
                p.getQuestionBangla(),
                p.getExplanationBangla(),
                p.getCategory(),
                p.getDifficulty(),
                p.getProblemType(),
                p.getDifficultyRating(),
                p.getCorrectAnswer(),
                p.getStatus(),
                p.isActive(),
                options,
                p.getCreatedBy().getId(),
                p.getCreatedBy().getName(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    private Problem findActiveProblem(UUID id) {
        return problemRepository.findById(id)
                .filter(Problem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));
    }

    private void assertCanEdit(Problem problem, User editor) {
        if (editor.getRole() == Role.ADMIN) return;
        if (!problem.getCreatedBy().getId().equals(editor.getId())) {
            throw new AccessDeniedException("এই সমস্যাটি সম্পাদনা করার অনুমতি আপনার নেই");
        }
    }

    private void validateProblemConstraints(
            ProblemType type,
            String correctAnswer,
            List<CreateProblemRequest.OptionRequest> options
    ) {
        if (type == ProblemType.MCQ) {
            if (options == null || options.size() != 4) {
                throw new InvalidProblemStateException("MCQ problem-এ ঠিক ৪টি option থাকতে হবে");
            }
            Set<String> keys = options.stream()
                    .map(CreateProblemRequest.OptionRequest::optionKey)
                    .collect(Collectors.toSet());
            if (!keys.equals(VALID_MCQ_KEYS)) {
                throw new InvalidProblemStateException("MCQ-এর option key অবশ্যই A, B, C এবং D হতে হবে");
            }
            if (!VALID_MCQ_KEYS.contains(correctAnswer)) {
                throw new InvalidProblemStateException("MCQ-এর correctAnswer অবশ্যই A, B, C অথবা D হতে হবে");
            }
        } else {
            if (options != null && !options.isEmpty()) {
                throw new InvalidProblemStateException("SHORT_ANSWER problem-এ option থাকতে পারবে না");
            }
        }
    }

    private List<ProblemOption> buildOptions(
            List<CreateProblemRequest.OptionRequest> requests,
            Problem problem,
            String correctAnswer
    ) {
        List<ProblemOption> result = new ArrayList<>();
        for (CreateProblemRequest.OptionRequest req : requests) {
            result.add(ProblemOption.builder()
                    .problem(problem)
                    .optionKey(req.optionKey())
                    .optionTextBangla(req.optionTextBangla())
                    .isCorrect(req.optionKey().equals(correctAnswer))
                    .build());
        }
        return result;
    }

    private String normaliseAnswer(ProblemType type, String answer) {
        return type == ProblemType.SHORT_ANSWER
                ? answer.trim().toLowerCase()
                : answer.trim().toUpperCase();
    }

    private Set<UUID> resolveSolvedIds(String email) {
        if (email == null) return new HashSet<>();
        return userRepository.findByEmail(email)
                .map(u -> new HashSet<>(submissionRepository
                        .findProblemIdsByStudentIdAndVerdict(u.getId(), Verdict.CORRECT)))
                .orElseGet(HashSet::new);
    }
}
