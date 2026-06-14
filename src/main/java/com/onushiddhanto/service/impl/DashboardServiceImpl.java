package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.ActivitySummaryResponse;
import com.onushiddhanto.dto.response.DashboardResponse;
import com.onushiddhanto.dto.response.DashboardStatsResponse;
import com.onushiddhanto.dto.response.ImprovementGraphResponse;
import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.dto.response.WeakTopicResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.StudentProfile;
import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.enums.Verdict;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.repository.RatingHistoryRepository;
import com.onushiddhanto.repository.StudentProfileRepository;
import com.onushiddhanto.repository.SubmissionRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.DashboardService;
import com.onushiddhanto.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final ZoneId DHAKA = ZoneId.of("Asia/Dhaka");
    private static final int STREAK_LOOKBACK_DAYS = 90;
    private static final int RATING_HISTORY_DAYS  = 180;

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CategoryRatingRepository categoryRatingRepository;
    private final SubmissionRepository submissionRepository;
    private final ContestRepository contestRepository;
    private final RatingHistoryRepository ratingHistoryRepository;
    private final RecommendationService recommendationService;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "dashboard", key = "#email")
    public DashboardResponse getDashboard(String email) {
        User user = findUserByEmail(email);
        UUID uid = user.getId();

        StudentProfile profile = studentProfileRepository.findByStudentId(uid).orElse(null);
        int totalSolved      = profile != null ? profile.getTotalSolved() : 0;
        int totalSubmissions = profile != null ? profile.getTotalSubmissions() : 0;
        double accuracy = totalSubmissions > 0
                ? Math.round((totalSolved * 100.0 / totalSubmissions) * 100.0) / 100.0
                : 0.0;

        long rank = userRepository.countByRoleAndOverallRatingGreaterThan(
                Role.STUDENT, user.getOverallRating()) + 1;

        Map<String, Integer> categoryRatings = getCategoryRatings(uid);
        Map<String, Integer> solvedByCategory = getSolvedByCategory(uid);

        // Recent 10 submissions with problem info
        List<DashboardResponse.RecentSubmissionEntry> recentSubs =
                submissionRepository.findRecentWithProblem(uid, PageRequest.of(0, 10))
                        .stream()
                        .map(s -> new DashboardResponse.RecentSubmissionEntry(
                                s.getId(),
                                s.getProblem().getId(),
                                s.getProblem().getTitleBangla(),
                                s.getProblem().getCategory().name(),
                                s.getVerdict(),
                                s.getTimeTakenSeconds(),
                                s.getSubmittedAt()))
                        .collect(Collectors.toList());

        // Streak from last 90 days of submissions
        Instant streakSince = Instant.now().minus(STREAK_LOOKBACK_DAYS, ChronoUnit.DAYS);
        int streak = calculateStreak(submissionRepository.findByStudentIdSince(uid, streakSince));

        // Upcoming SCHEDULED contests (next 5)
        List<DashboardResponse.UpcomingContestEntry> upcoming =
                contestRepository.findByStatusOrderByStartTimeAsc(ContestStatus.SCHEDULED)
                        .stream()
                        .limit(5)
                        .map(c -> new DashboardResponse.UpcomingContestEntry(
                                c.getId(), c.getTitle(),
                                c.getStartTime(), c.getEndTime(),
                                c.getDurationMinutes(), c.getStatus()))
                        .collect(Collectors.toList());

        // Personalised recommendations (5 problems)
        List<ProblemSummaryResponse> recommended = recommendationService.getRecommendations(email, 5);

        // Overall rating history — last 6 months
        Instant historySince = Instant.now().minus(RATING_HISTORY_DAYS, ChronoUnit.DAYS);
        List<DashboardResponse.RatingHistoryEntry> ratingHistory =
                ratingHistoryRepository.findOverallHistorySince(uid, historySince)
                        .stream()
                        .map(rh -> new DashboardResponse.RatingHistoryEntry(
                                rh.getRecordedAt(), rh.getRatingAfter()))
                        .collect(Collectors.toList());

        return new DashboardResponse(
                user.getOverallRating(), rank,
                categoryRatings,
                totalSolved, totalSubmissions, accuracy,
                solvedByCategory,
                streak,
                recentSubs, upcoming, recommended, ratingHistory);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "dashboard-stats", key = "#email")
    public DashboardStatsResponse getStats(String email) {
        User user = findUserByEmail(email);
        UUID uid = user.getId();

        StudentProfile profile = studentProfileRepository.findByStudentId(uid).orElse(null);
        int totalSolved      = profile != null ? profile.getTotalSolved() : 0;
        int totalSubmissions = profile != null ? profile.getTotalSubmissions() : 0;
        double accuracy = totalSubmissions > 0
                ? Math.round((totalSolved * 100.0 / totalSubmissions) * 100.0) / 100.0
                : 0.0;

        long rank = userRepository.countByRoleAndOverallRatingGreaterThan(
                Role.STUDENT, user.getOverallRating()) + 1;

        Instant since = Instant.now().minus(STREAK_LOOKBACK_DAYS, ChronoUnit.DAYS);
        int streak = calculateStreak(submissionRepository.findByStudentIdSince(uid, since));

        return new DashboardStatsResponse(
                user.getOverallRating(), rank,
                totalSolved, totalSubmissions, accuracy,
                profile != null ? profile.getAvgSolveTimeSeconds() : null,
                streak,
                getCategoryRatings(uid),
                getSolvedByCategory(uid));
    }

    @Override
    @Transactional(readOnly = true)
    public ActivitySummaryResponse getActivity(String email) {
        User user = findUserByEmail(email);
        Instant since = Instant.now().minus(30, ChronoUnit.DAYS);
        List<Submission> submissions = submissionRepository.findByStudentIdSince(user.getId(), since);

        // Group by local date (Dhaka timezone)
        Map<LocalDate, int[]> grouped = new TreeMap<>();
        for (Submission s : submissions) {
            LocalDate date = s.getSubmittedAt().atZone(DHAKA).toLocalDate();
            int[] counts = grouped.computeIfAbsent(date, k -> new int[]{0, 0});
            counts[0]++;
            if (s.getVerdict() == Verdict.CORRECT) counts[1]++;
        }

        List<ActivitySummaryResponse.DayActivity> activities = grouped.entrySet().stream()
                .map(e -> new ActivitySummaryResponse.DayActivity(
                        e.getKey(), e.getValue()[0], e.getValue()[1]))
                .collect(Collectors.toList());

        int totalCorrect = (int) submissions.stream()
                .filter(s -> s.getVerdict() == Verdict.CORRECT).count();

        return new ActivitySummaryResponse(
                activities, grouped.size(), submissions.size(), totalCorrect);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "improvement-graph", key = "#email")
    public ImprovementGraphResponse getImprovementGraph(String email) {
        User user = findUserByEmail(email);
        UUID uid = user.getId();
        Instant since = Instant.now().minus(RATING_HISTORY_DAYS, ChronoUnit.DAYS);

        List<ImprovementGraphResponse.RatingDataPoint> overall =
                ratingHistoryRepository.findOverallHistorySince(uid, since)
                        .stream()
                        .map(rh -> new ImprovementGraphResponse.RatingDataPoint(
                                rh.getRecordedAt(), rh.getRatingAfter()))
                        .collect(Collectors.toList());

        Map<String, List<ImprovementGraphResponse.RatingDataPoint>> categoryMap = new LinkedHashMap<>();
        for (Category cat : Category.values()) {
            List<ImprovementGraphResponse.RatingDataPoint> points =
                    ratingHistoryRepository
                            .findByStudentIdAndCategoryOrderByRecordedAtAsc(uid, cat)
                            .stream()
                            .filter(rh -> rh.getRecordedAt().isAfter(since))
                            .map(rh -> new ImprovementGraphResponse.RatingDataPoint(
                                    rh.getRecordedAt(), rh.getRatingAfter()))
                            .collect(Collectors.toList());
            if (!points.isEmpty()) {
                categoryMap.put(cat.name(), points);
            }
        }

        return new ImprovementGraphResponse(overall, categoryMap);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "weak-topics", key = "#email")
    public List<WeakTopicResponse> getWeakTopics(String email) {
        User user = findUserByEmail(email);
        int overallRating = user.getOverallRating();

        return categoryRatingRepository.findByStudentId(user.getId())
                .stream()
                .map(cr -> new WeakTopicResponse(
                        cr.getCategory().name(),
                        cr.getCategory().getBanglaName(),
                        cr.getRating(),
                        overallRating,
                        overallRating - cr.getRating()))
                .sorted(Comparator.comparingInt(WeakTopicResponse::gap).reversed())
                .collect(Collectors.toList());
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private int calculateStreak(List<Submission> submissions) {
        Set<LocalDate> solveDates = submissions.stream()
                .filter(s -> s.getVerdict() == Verdict.CORRECT)
                .map(s -> s.getSubmittedAt().atZone(DHAKA).toLocalDate())
                .collect(Collectors.toSet());

        LocalDate check = LocalDate.now(DHAKA);
        if (!solveDates.contains(check)) {
            check = check.minusDays(1);
        }

        int streak = 0;
        while (solveDates.contains(check)) {
            streak++;
            check = check.minusDays(1);
        }
        return streak;
    }

    private Map<String, Integer> getCategoryRatings(UUID studentId) {
        return categoryRatingRepository.findByStudentId(studentId)
                .stream()
                .collect(Collectors.toMap(
                        cr -> cr.getCategory().name(),
                        CategoryRating::getRating));
    }

    private Map<String, Integer> getSolvedByCategory(UUID studentId) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Object[] row : submissionRepository.countSolvedByCategory(studentId)) {
            Category cat = (Category) row[0];
            long count   = (long) row[1];
            result.put(cat.name(), (int) count);
        }
        return result;
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
