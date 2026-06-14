package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.response.GlobalLeaderboardEntryResponse;
import com.onushiddhanto.dto.response.MyRankResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.StudentProfile;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.StudentProfileRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.GlobalLeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GlobalLeaderboardServiceImpl implements GlobalLeaderboardService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CategoryRatingRepository categoryRatingRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "leaderboard",
               key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<GlobalLeaderboardEntryResponse> getLeaderboard(Pageable pageable) {
        Page<User> page = userRepository.findStudentsByRatingDesc(Role.STUDENT, pageable);

        List<UUID> ids = page.getContent().stream()
                .map(User::getId)
                .collect(Collectors.toList());

        Map<UUID, StudentProfile> profileMap = studentProfileRepository
                .findByStudentIdIn(ids)
                .stream()
                .collect(Collectors.toMap(sp -> sp.getStudent().getId(), sp -> sp));

        long offset = (long) pageable.getPageNumber() * pageable.getPageSize();
        List<GlobalLeaderboardEntryResponse> entries = buildEntries(page.getContent(), profileMap, offset);

        return new PageImpl<>(entries, pageable, page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "category-leaderboard",
               key = "#category.name() + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<GlobalLeaderboardEntryResponse> getCategoryLeaderboard(
            Category category, Pageable pageable) {

        Page<CategoryRating> page =
                categoryRatingRepository.findByCategoryOrderByRatingDesc(category, pageable);

        long offset = (long) pageable.getPageNumber() * pageable.getPageSize();
        List<GlobalLeaderboardEntryResponse> entries = new java.util.ArrayList<>();

        for (int i = 0; i < page.getContent().size(); i++) {
            CategoryRating cr = page.getContent().get(i);
            User u = cr.getStudent();
            StudentProfile sp = studentProfileRepository.findByStudentId(u.getId()).orElse(null);
            entries.add(toEntry(offset + i + 1, u, sp));
        }

        return new PageImpl<>(entries, pageable, page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public MyRankResponse getMyRank(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));

        long globalRank = userRepository.countByRoleAndOverallRatingGreaterThan(
                Role.STUDENT, user.getOverallRating()) + 1;
        long totalStudents = userRepository.countByRole(Role.STUDENT);

        Map<String, Long> categoryRanks = new LinkedHashMap<>();
        for (CategoryRating cr : categoryRatingRepository.findByStudentId(user.getId())) {
            long catRank = categoryRatingRepository.countByCategoryAndRatingGreaterThan(
                    cr.getCategory(), cr.getRating()) + 1;
            categoryRanks.put(cr.getCategory().name(), catRank);
        }

        return new MyRankResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getOverallRating(),
                globalRank,
                totalStudents,
                categoryRanks);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<GlobalLeaderboardEntryResponse> buildEntries(
            List<User> users, Map<UUID, StudentProfile> profileMap, long offset) {

        List<GlobalLeaderboardEntryResponse> result = new java.util.ArrayList<>(users.size());
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            result.add(toEntry(offset + i + 1, u, profileMap.get(u.getId())));
        }
        return result;
    }

    private GlobalLeaderboardEntryResponse toEntry(long rank, User u, StudentProfile sp) {
        return new GlobalLeaderboardEntryResponse(
                rank,
                u.getId(),
                u.getUsername(),
                u.getName(),
                u.getGrade(),
                u.getInstitution(),
                u.getOverallRating(),
                sp != null ? sp.getTotalSolved() : 0,
                sp != null ? sp.getContestsParticipated() : 0);
    }
}
