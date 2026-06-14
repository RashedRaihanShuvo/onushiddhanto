package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.ProblemRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    /**
     * How many candidate problems to fetch per category from the DB before shuffling.
     * Weak categories get WEAK_FACTOR × this many candidates.
     */
    private static final int CANDIDATES_PER_CATEGORY = 4;
    private static final int WEAK_FACTOR = 2;

    /** A category is considered "weak" when its rating trails the overall rating by this margin. */
    private static final int WEAKNESS_THRESHOLD = 50;

    private static final int RATING_BELOW = 150;
    private static final int RATING_ABOVE = 250;

    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final CategoryRatingRepository categoryRatingRepository;
    private final ProblemRepository problemRepository;
    private final ProblemServiceImpl problemServiceImpl;

    @Override
    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> getRecommendations(String studentEmail, int limit) {
        log.debug("Building recommendations for {} limit={}", studentEmail, limit);

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", studentEmail));

        int overallRating = student.getOverallRating();

        List<UUID> solvedIdsList = submissionRepository.findProblemIdsByStudentIdAndVerdict(
                student.getId(), Verdict.CORRECT);
        Set<UUID> solvedIds = new HashSet<>(solvedIdsList);

        Map<Category, Integer> catRatingMap = buildCategoryRatingMap(student.getId(), overallRating);

        List<Problem> pool = new ArrayList<>();

        for (Category cat : Category.values()) {
            int catRating = catRatingMap.get(cat);
            boolean weak = catRating < overallRating - WEAKNESS_THRESHOLD;
            int count = weak ? CANDIDATES_PER_CATEGORY * WEAK_FACTOR : CANDIDATES_PER_CATEGORY;

            int minR = Math.max(800, catRating - RATING_BELOW);
            int maxR = Math.min(3500, catRating + RATING_ABOVE);

            Pageable p = PageRequest.of(0, count);
            List<Problem> catCandidates = solvedIdsList.isEmpty()
                    ? problemRepository.findEligibleInRange(ProblemStatus.PUBLISHED, minR, maxR, p)
                    : problemRepository.findEligibleExcluding(ProblemStatus.PUBLISHED, minR, maxR, solvedIdsList, p);

            pool.addAll(catCandidates);
            log.debug("cat={} rating={} weak={} fetched={}", cat, catRating, weak, catCandidates.size());
        }

        // Deduplicate while preserving category diversity order, then shuffle for random factor
        Set<UUID> seen = new LinkedHashSet<>();
        List<Problem> unique = pool.stream()
                .filter(prob -> seen.add(prob.getId()))
                .collect(Collectors.toList());

        Collections.shuffle(unique);

        return unique.stream()
                .limit(limit)
                .map(prob -> problemServiceImpl.toSummary(prob, solvedIds))
                .collect(Collectors.toList());
    }

    /**
     * Builds a map of Category → student rating.
     * Categories with no recorded rating default to the student's overall rating,
     * so they are treated as neutral rather than strong or weak.
     */
    private Map<Category, Integer> buildCategoryRatingMap(UUID studentId, int overallRating) {
        Map<Category, Integer> map = new EnumMap<>(Category.class);
        for (Category cat : Category.values()) {
            map.put(cat, overallRating);
        }
        for (CategoryRating cr : categoryRatingRepository.findByStudentId(studentId)) {
            map.put(cr.getCategory(), cr.getRating());
        }
        return map;
    }
}
