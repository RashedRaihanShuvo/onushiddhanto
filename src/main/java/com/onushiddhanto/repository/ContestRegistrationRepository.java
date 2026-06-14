package com.onushiddhanto.repository;

import com.onushiddhanto.entity.ContestRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContestRegistrationRepository extends JpaRepository<ContestRegistration, UUID> {

    boolean existsByContestIdAndStudentId(UUID contestId, UUID studentId);

    Optional<ContestRegistration> findByContestIdAndStudentId(UUID contestId, UUID studentId);

    long countByContestId(UUID contestId);

    /** Fetches all registrations for a contest together with student info — avoids N+1. */
    @Query("""
            SELECT cr FROM ContestRegistration cr
            JOIN FETCH cr.student
            WHERE cr.contest.id = :contestId
            """)
    List<ContestRegistration> findByContestIdWithStudent(@Param("contestId") UUID contestId);
}
