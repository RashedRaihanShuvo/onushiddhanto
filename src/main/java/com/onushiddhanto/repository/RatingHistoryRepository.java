package com.onushiddhanto.repository;

import com.onushiddhanto.entity.RatingHistory;
import com.onushiddhanto.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RatingHistoryRepository extends JpaRepository<RatingHistory, UUID> {

    // Overall rating history for a student (category IS NULL), newest first — for rating graph
    Page<RatingHistory> findByStudentIdAndCategoryIsNullOrderByRecordedAtDesc(
            UUID studentId, Pageable pageable);

    // Category sub-rating history, oldest first — for improvement graph
    List<RatingHistory> findByStudentIdAndCategoryOrderByRecordedAtAsc(
            UUID studentId, Category category);

    // All overall rating changes for a specific contest (used for idempotency check)
    boolean existsByContestIdAndCategoryIsNull(UUID contestId);

    // All contest rating history rows — for building the full contest leaderboard
    List<RatingHistory> findByContestIdAndCategoryIsNull(UUID contestId);

    // ── Dashboard / improvement graph queries (phase 4) ───────────────────────

    /** Overall rating history since a given instant — for the 6-month graph. */
    @Query("""
            SELECT rh FROM RatingHistory rh
            WHERE rh.student.id = :studentId
              AND rh.category IS NULL
              AND rh.recordedAt >= :since
            ORDER BY rh.recordedAt ASC
            """)
    List<RatingHistory> findOverallHistorySince(
            @Param("studentId") UUID studentId,
            @Param("since") Instant since
    );
}
