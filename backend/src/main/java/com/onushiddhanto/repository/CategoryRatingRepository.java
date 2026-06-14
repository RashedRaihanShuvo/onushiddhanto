package com.onushiddhanto.repository;

import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRatingRepository extends JpaRepository<CategoryRating, UUID> {

    List<CategoryRating> findByStudentId(UUID studentId);

    Optional<CategoryRating> findByStudentIdAndCategory(UUID studentId, Category category);

    // ── Leaderboard queries (phase 4) ─────────────────────────────────────────

    Page<CategoryRating> findByCategoryOrderByRatingDesc(Category category, Pageable pageable);

    long countByCategoryAndRatingGreaterThan(Category category, int rating);
}
