package com.onushiddhanto.entity;

import com.onushiddhanto.enums.Verdict;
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
 * A single answer attempt by a student on one problem.
 *
 * <p>{@code contest} is nullable: a null value indicates a practice submission
 * (outside any contest). {@code isPractice} is a denormalised flag for fast
 * filtering without a null-check join.</p>
 *
 * <p>Rating columns are snapshotted at submission time so that the history is
 * accurate even if the rating algorithm is recalibrated later.</p>
 */
@Entity
@Table(
        name = "submissions",
        indexes = {
                @Index(name = "idx_submissions_student_id", columnList = "student_id"),
                @Index(name = "idx_submissions_problem_id", columnList = "problem_id"),
                @Index(name = "idx_submissions_contest_id", columnList = "contest_id"),
                @Index(name = "idx_submissions_student_problem", columnList = "student_id, problem_id"),
                @Index(name = "idx_submissions_student_contest", columnList = "student_id, contest_id"),
                @Index(name = "idx_submissions_submitted_at", columnList = "submitted_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    /** Null for practice submissions. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id")
    private Contest contest;

    @Column(name = "submitted_answer", nullable = false, length = 1000)
    private String submittedAnswer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Verdict verdict;

    /** Wall-clock seconds the student spent on this problem before submitting. */
    @Column(name = "time_taken_seconds", nullable = false)
    private int timeTakenSeconds;

    @Column(name = "rating_before", nullable = false)
    private int ratingBefore;

    @Column(name = "rating_after", nullable = false)
    private int ratingAfter;

    @Column(name = "rating_delta", nullable = false)
    private int ratingDelta;

    /** True = practice mode; false = contest mode. Denormalised from contest == null. */
    @Column(name = "is_practice", nullable = false)
    private boolean isPractice;

    @Column(name = "submitted_at", nullable = false)
    @Builder.Default
    private Instant submittedAt = Instant.now();
}
