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

import java.time.Instant;

/**
 * Records a student's explicit registration for a contest.
 *
 * <p>Only registered students appear on the leaderboard.
 * Registration closes 30 minutes before the contest start time.</p>
 */
@Entity
@Table(
        name = "contest_registrations",
        indexes = {
                @Index(name = "idx_contest_reg_contest_id", columnList = "contest_id"),
                @Index(name = "idx_contest_reg_student_id", columnList = "student_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_contest_registration",
                        columnNames = {"contest_id", "student_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestRegistration extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;
}
