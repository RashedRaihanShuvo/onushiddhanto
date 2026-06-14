package com.onushiddhanto.entity;

import com.onushiddhanto.enums.ContestStatus;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A timed contest on the platform.
 *
 * <p>{@code status} is persisted rather than computed so that queries like
 * "give me all LIVE contests" can use the {@code idx_contests_status_start}
 * index instead of scanning all rows with a time comparison.</p>
 */
@Entity
@Table(
        name = "contests",
        indexes = {
                @Index(name = "idx_contests_status_start", columnList = "status, start_time"),
                @Index(name = "idx_contests_start_time", columnList = "start_time"),
                @Index(name = "idx_contests_created_by", columnList = "created_by_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contest extends BaseEntity {

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "description_bangla", columnDefinition = "TEXT")
    private String descriptionBangla;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    /** Total contest duration in minutes (denormalised from start/end for quick display). */
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ContestStatus status = ContestStatus.UPCOMING;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @OneToMany(
            mappedBy = "contest",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @OrderBy("problemOrder ASC")
    @Builder.Default
    private List<ContestProblem> contestProblems = new ArrayList<>();
}
