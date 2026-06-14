package com.onushiddhanto.entity;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * A single logical problem on the platform.
 *
 * <p>Both MCQ and SHORT_ANSWER problems share this table.
 * MCQ problems link to exactly four {@link ProblemOption} rows.
 * {@code correctAnswer} holds 'A'/'B'/'C'/'D' for MCQ or the expected text
 * for SHORT_ANSWER (trimmed, lower-cased before comparison).</p>
 */
@Entity
@Table(
        name = "problems",
        indexes = {
                @Index(name = "idx_problems_category", columnList = "category"),
                @Index(name = "idx_problems_difficulty", columnList = "difficulty"),
                @Index(name = "idx_problems_difficulty_rating", columnList = "difficulty_rating"),
                @Index(name = "idx_problems_category_difficulty_rating",
                        columnList = "category, difficulty_rating"),
                @Index(name = "idx_problems_created_by", columnList = "created_by_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Problem extends BaseEntity {

    @Column(name = "title_bangla", nullable = false, length = 500)
    private String titleBangla;

    @Column(name = "question_bangla", nullable = false, columnDefinition = "TEXT")
    private String questionBangla;

    @Column(name = "explanation_bangla", columnDefinition = "TEXT")
    private String explanationBangla;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(name = "problem_type", nullable = false, length = 20)
    private ProblemType problemType;

    /**
     * Codeforces-style numeric rating of this problem (800–3500).
     * Used by the Elo engine to compute rating deltas.
     */
    @Column(name = "difficulty_rating", nullable = false)
    private int difficultyRating;

    /**
     * For MCQ: 'A', 'B', 'C', or 'D'.
     * For SHORT_ANSWER: the expected answer (normalised to lowercase, trimmed).
     */
    @Column(name = "correct_answer", nullable = false, length = 500)
    private String correctAnswer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProblemStatus status = ProblemStatus.DRAFT;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @OneToMany(
            mappedBy = "problem",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @OrderBy("optionKey ASC")
    @Builder.Default
    private List<ProblemOption> options = new ArrayList<>();
}
