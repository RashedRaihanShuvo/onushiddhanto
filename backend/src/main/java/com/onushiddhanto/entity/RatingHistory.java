package com.onushiddhanto.entity;

import com.onushiddhanto.enums.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Immutable audit trail of every rating change for a student.
 *
 * <p>{@code category} is null when this record represents the overall rating change.
 * A single contest result typically produces one overall RatingHistory row plus
 * one row per affected category.</p>
 *
 * <p>Rows in this table are never updated — only appended. This lets the frontend
 * render a full improvement graph over time.</p>
 */
@Entity
@Table(
        name = "rating_history",
        indexes = {
                @Index(name = "idx_rating_history_student_id", columnList = "student_id"),
                @Index(name = "idx_rating_history_student_recorded",
                        columnList = "student_id, recorded_at"),
                @Index(name = "idx_rating_history_contest_id", columnList = "contest_id"),
                @Index(name = "idx_rating_history_category", columnList = "category")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    /** Non-null for contest-triggered rating changes. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id")
    private Contest contest;

    /** Non-null for practice-triggered rating changes. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id")
    private Submission submission;

    @Column(name = "rating_before", nullable = false)
    private int ratingBefore;

    @Column(name = "rating_after", nullable = false)
    private int ratingAfter;

    @Column(name = "rating_delta", nullable = false)
    private int ratingDelta;

    /**
     * Null = this record tracks the overall rating.
     * Non-null = this record tracks the sub-rating for a specific category.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Category category;

    /**
     * Human-readable reason code, e.g. {@code "CONTEST_RESULT"} or
     * {@code "PRACTICE_SOLVE"}.  Stored as plain text, not an enum, to stay
     * open for extension without a schema migration.
     */
    @Column(name = "change_reason", nullable = false, length = 50)
    private String changeReason;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant recordedAt = Instant.now();
}
