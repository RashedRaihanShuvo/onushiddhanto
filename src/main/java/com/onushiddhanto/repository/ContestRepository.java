package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.enums.ContestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ContestRepository extends JpaRepository<Contest, UUID> {

    Page<Contest> findByStatus(ContestStatus status, Pageable pageable);

    List<Contest> findByStatus(ContestStatus status);

    Page<Contest> findByStatusIn(List<ContestStatus> statuses, Pageable pageable);

    /** SCHEDULED contests whose start time has passed — for SCHEDULED → LIVE transition. */
    @Query("""
            SELECT c FROM Contest c
            WHERE c.status = 'SCHEDULED' AND c.startTime <= :now
            """)
    List<Contest> findScheduledContestsToStart(@Param("now") Instant now);

    /** LIVE contests whose end time has passed — for LIVE → ENDED transition. */
    @Query("""
            SELECT c FROM Contest c
            WHERE c.status = 'LIVE' AND c.endTime <= :now
            """)
    List<Contest> findLiveContestsToEnd(@Param("now") Instant now);

    /** Upcoming (SCHEDULED) contests ordered by soonest first. */
    List<Contest> findByStatusOrderByStartTimeAsc(ContestStatus status);
}
