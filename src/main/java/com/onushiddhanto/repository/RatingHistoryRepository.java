package com.onushiddhanto.repository;

import com.onushiddhanto.entity.RatingHistory;
import com.onushiddhanto.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RatingHistoryRepository extends JpaRepository<RatingHistory, UUID> {

    // Overall rating history for a student (category IS NULL), newest first — for rating graph
    Page<RatingHistory> findByStudentIdAndCategoryIsNullOrderByRecordedAtDesc(
            UUID studentId, Pageable pageable);

    // Category sub-rating history, newest first
    List<RatingHistory> findByStudentIdAndCategoryOrderByRecordedAtAsc(
            UUID studentId, Category category);

    // All overall rating changes for a specific contest (used for idempotency check)
    boolean existsByContestIdAndCategoryIsNull(UUID contestId);

    // All contest rating history rows — for building the full contest leaderboard
    List<RatingHistory> findByContestIdAndCategoryIsNull(UUID contestId);
}
