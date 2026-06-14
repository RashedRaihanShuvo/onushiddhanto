package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.entity.*;
import com.onushiddhanto.enums.*;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecommendationService Unit Tests")
class RecommendationServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private SubmissionRepository submissionRepository;
    @Mock private CategoryRatingRepository categoryRatingRepository;
    @Mock private ProblemRepository problemRepository;
    @Mock private ProblemServiceImpl problemServiceImpl;

    @InjectMocks
    private RecommendationServiceImpl recommendationService;

    private User student;
    private User admin;
    private static final String STUDENT_EMAIL = "student@test.com";
    private static final int STUDENT_RATING = 1200;

    @BeforeEach
    void setUp() {
        admin = User.builder()
                .name("Admin").username("admin").email("admin@test.com")
                .passwordHash("hash").role(Role.ADMIN).overallRating(1500).enabled(true)
                .build();
        admin.setId(UUID.randomUUID());

        student = User.builder()
                .name("Student").username("student").email(STUDENT_EMAIL)
                .passwordHash("hash").role(Role.STUDENT)
                .overallRating(STUDENT_RATING).enabled(true)
                .build();
        student.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("recommend_withinRatingRange → student rating ± range-এর problem আসে")
    void recommend_withinRatingRange() {
        List<Problem> candidateProblems = List.of(
                buildProblem("P1", 1100, Category.MATHEMATICAL_LOGIC),
                buildProblem("P2", 1300, Category.ALGORITHMIC_THINKING),
                buildProblem("P3", 1400, Category.DATA_INTERPRETATION)
        );

        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.of(student));
        when(submissionRepository.findProblemIdsByStudentIdAndVerdict(any(), any()))
                .thenReturn(Collections.emptyList());
        when(categoryRatingRepository.findByStudentId(any())).thenReturn(Collections.emptyList());
        when(problemRepository.findEligibleInRange(eq(ProblemStatus.PUBLISHED), anyInt(), anyInt(), any(Pageable.class)))
                .thenAnswer(inv -> {
                    int minR = inv.getArgument(1);
                    int maxR = inv.getArgument(2);
                    return candidateProblems.stream()
                            .filter(p -> p.getDifficultyRating() >= minR && p.getDifficultyRating() <= maxR)
                            .collect(Collectors.toList());
                });
        when(problemServiceImpl.toSummary(any(Problem.class), any(Set.class)))
                .thenAnswer(inv -> buildSummary(inv.getArgument(0)));

        List<ProblemSummaryResponse> results = recommendationService.getRecommendations(STUDENT_EMAIL, 5);

        assertThat(results).isNotNull().isNotEmpty();
        results.forEach(r ->
                assertThat(r.difficultyRating())
                        .isBetween(STUDENT_RATING - 200, STUDENT_RATING + 300)
        );
    }

    @Test
    @DisplayName("recommend_excludesSolved → already solved problems are excluded")
    void recommend_excludesSolved() {
        Problem solvedProblem = buildProblem("Solved P1", 1200, Category.MATHEMATICAL_LOGIC);
        solvedProblem.setId(UUID.randomUUID());
        Problem unsolved = buildProblem("Unsolved P1", 1200, Category.MATHEMATICAL_LOGIC);
        unsolved.setId(UUID.randomUUID());

        List<UUID> solvedIds = List.of(solvedProblem.getId());

        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.of(student));
        when(submissionRepository.findProblemIdsByStudentIdAndVerdict(any(), any()))
                .thenReturn(solvedIds);
        when(categoryRatingRepository.findByStudentId(any())).thenReturn(Collections.emptyList());
        when(problemRepository.findEligibleExcluding(
                eq(ProblemStatus.PUBLISHED), anyInt(), anyInt(), eq(solvedIds), any(Pageable.class)))
                .thenReturn(List.of(unsolved));
        when(problemServiceImpl.toSummary(eq(unsolved), any(Set.class)))
                .thenReturn(buildSummary(unsolved));

        List<ProblemSummaryResponse> results = recommendationService.getRecommendations(STUDENT_EMAIL, 5);

        List<UUID> returnedIds = results.stream()
                .map(ProblemSummaryResponse::id)
                .collect(Collectors.toList());
        assertThat(returnedIds).doesNotContain(solvedProblem.getId());
        verify(problemRepository, atLeastOnce())
                .findEligibleExcluding(any(), anyInt(), anyInt(), eq(solvedIds), any(Pageable.class));
    }

    @Test
    @DisplayName("recommend_weakCategoryBias → দুর্বল category থেকে WEAK_FACTOR গুণ বেশি candidate fetch হয়")
    void recommend_weakCategoryBias_fetchesMoreFromWeakCategories() {
        // MATHEMATICAL_LOGIC rating 900 < 1200-50 → weak
        CategoryRating weakMath = CategoryRating.builder()
                .student(student).category(Category.MATHEMATICAL_LOGIC).rating(900).build();
        weakMath.setId(UUID.randomUUID());

        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.of(student));
        when(submissionRepository.findProblemIdsByStudentIdAndVerdict(any(), any()))
                .thenReturn(Collections.emptyList());
        when(categoryRatingRepository.findByStudentId(student.getId()))
                .thenReturn(List.of(weakMath));
        when(problemRepository.findEligibleInRange(any(), anyInt(), anyInt(), any(Pageable.class)))
                .thenReturn(Collections.emptyList());

        recommendationService.getRecommendations(STUDENT_EMAIL, 5);

        // Weak category → Pageable size = CANDIDATES_PER_CATEGORY * WEAK_FACTOR = 4 * 2 = 8
        verify(problemRepository, atLeastOnce()).findEligibleInRange(
                eq(ProblemStatus.PUBLISHED),
                anyInt(), anyInt(),
                argThat(p -> p.getPageSize() == 8)
        );
    }

    @Test
    @DisplayName("recommend_randomVariation → pool-shuffle가 작동하여 valid subset을 return함")
    @RepeatedTest(value = 3, name = "Shuffle check {currentRepetition}/{totalRepetitions}")
    void recommend_randomVariation_returnsValidSubset() {
        List<Problem> largePool = IntStream.range(0, 20)
                .mapToObj(i -> buildProblem("Problem " + i, 1100 + i * 10,
                        Category.values()[i % Category.values().length]))
                .peek(p -> p.setId(UUID.randomUUID()))
                .collect(Collectors.toList());

        // Each category call returns a different slice so dedup produces enough unique problems
        AtomicInteger callIdx = new AtomicInteger(0);

        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.of(student));
        when(submissionRepository.findProblemIdsByStudentIdAndVerdict(any(), any()))
                .thenReturn(Collections.emptyList());
        when(categoryRatingRepository.findByStudentId(any())).thenReturn(Collections.emptyList());
        when(problemRepository.findEligibleInRange(any(), anyInt(), anyInt(), any(Pageable.class)))
                .thenAnswer(inv -> {
                    int i = callIdx.getAndIncrement();
                    Pageable p = inv.getArgument(3);
                    int start = i * p.getPageSize();
                    int end = Math.min(start + p.getPageSize(), largePool.size());
                    if (start >= largePool.size()) return Collections.emptyList();
                    return largePool.subList(start, end);
                });
        when(problemServiceImpl.toSummary(any(Problem.class), any(Set.class)))
                .thenAnswer(inv -> buildSummary(inv.getArgument(0)));

        List<ProblemSummaryResponse> results = recommendationService.getRecommendations(STUDENT_EMAIL, 5);

        assertThat(results).isNotNull().hasSizeGreaterThanOrEqualTo(5);
        List<UUID> poolIds = largePool.stream().map(Problem::getId).collect(Collectors.toList());
        results.forEach(r -> assertThat(poolIds).contains(r.id()));
    }

    @Test
    @DisplayName("recommend_userNotFound → ResourceNotFoundException throw করে")
    void recommend_userNotFound_throwsException() {
        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recommendationService.getRecommendations(STUDENT_EMAIL, 5))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Problem buildProblem(String title, int rating, Category category) {
        Problem p = Problem.builder()
                .titleBangla(title).questionBangla("Test?")
                .category(category).difficulty(Difficulty.MEDIUM)
                .problemType(ProblemType.MCQ).difficultyRating(rating)
                .correctAnswer("A").createdBy(admin)
                .status(ProblemStatus.PUBLISHED).options(new ArrayList<>())
                .build();
        p.setId(UUID.randomUUID());
        return p;
    }

    private ProblemSummaryResponse buildSummary(Problem p) {
        return new ProblemSummaryResponse(
                p.getId(), p.getTitleBangla(), p.getCategory(), p.getDifficulty(),
                p.getProblemType(), p.getDifficultyRating(), p.getStatus(), false);
    }
}
