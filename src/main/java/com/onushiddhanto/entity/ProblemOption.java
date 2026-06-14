package com.onushiddhanto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One of the four answer choices for an MCQ problem.
 *
 * <p>{@code optionKey} is always one of {'A','B','C','D'}.
 * Exactly one option per problem must have {@code isCorrect = true}.</p>
 */
@Entity
@Table(
        name = "problem_options",
        indexes = @Index(name = "idx_problem_options_problem_id", columnList = "problem_id"),
        uniqueConstraints = @UniqueConstraint(
                name = "uq_problem_option_key",
                columnNames = {"problem_id", "option_key"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    /** 'A', 'B', 'C', or 'D' */
    @Column(name = "option_key", nullable = false, length = 1)
    private String optionKey;

    @Column(name = "option_text_bangla", nullable = false, columnDefinition = "TEXT")
    private String optionTextBangla;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;
}
