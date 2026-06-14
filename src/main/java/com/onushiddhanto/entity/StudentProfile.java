package com.onushiddhanto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Extended profile for STUDENT-role users.
 *
 * <p>Holds aggregate statistics that are too expensive to recompute on every
 * request (totalSolved, etc.). Kept in a separate table so ADMIN/PROBLEM_SETTER
 * rows in {@code users} carry no student-specific columns.</p>
 */
@Entity
@Table(
        name = "student_profiles",
        indexes = @Index(name = "idx_student_profiles_user_id", columnList = "user_id", unique = true)
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User student;

    @Column(name = "total_solved", nullable = false)
    @Builder.Default
    private int totalSolved = 0;

    @Column(name = "total_submissions", nullable = false)
    @Builder.Default
    private int totalSubmissions = 0;

    @Column(name = "contests_participated", nullable = false)
    @Builder.Default
    private int contestsParticipated = 0;

    /** Average time (seconds) to solve a problem correctly. */
    @Column(name = "avg_solve_time_seconds")
    private Integer avgSolveTimeSeconds;

    @Column(length = 500)
    private String bio;
}
