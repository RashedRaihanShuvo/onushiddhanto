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
 * Join entity between {@link Contest} and {@link Problem}.
 *
 * <p>Carries extra fields (display order, point value) that a plain
 * {@code @ManyToMany} join-table cannot hold, so we model it as a full entity.</p>
 */
@Entity
@Table(
        name = "contest_problems",
        indexes = {
                @Index(name = "idx_contest_problems_contest_id", columnList = "contest_id"),
                @Index(name = "idx_contest_problems_problem_id", columnList = "problem_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_contest_problem",
                        columnNames = {"contest_id", "problem_id"}
                ),
                @UniqueConstraint(
                        name = "uq_contest_problem_order",
                        columnNames = {"contest_id", "problem_order"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestProblem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    /** 1-based display position of this problem within the contest. */
    @Column(name = "problem_order", nullable = false)
    private int problemOrder;

    /** Full marks awarded for a CORRECT verdict on this problem in this contest. */
    @Column(name = "point_value", nullable = false)
    @Builder.Default
    private int pointValue = 100;
}
