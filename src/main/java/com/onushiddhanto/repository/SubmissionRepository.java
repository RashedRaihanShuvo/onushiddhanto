package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.enums.Verdict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    // ── Existing queries (phase 1) ────────────────────────────────────────────

    @Query("""
            SELECT DISTINCT s.problem.id FROM Submission s
            WHERE s.student.id = :studentId AND s.verdict = :verdict
            """)
    List<UUID> findProblemIdsByStudentIdAndVerdict(
            @Param("studentId") UUID studentId,
            @Param("verdict") Verdict verdict
    );

    boolean existsByStudentIdAndProblemIdAndVerdict(UUID studentId, UUID problemId, Verdict verdict);

    // ── History queries ───────────────────────────────────────────────────────

    Page<Submission> findByStudentIdOrderBySubmittedAtDesc(UUID studentId, Pageable pageable);

    List<Submission> findByStudentIdAndProblemIdOrderBySubmittedAtDesc(UUID studentId, UUID problemId);

    // ── Aggregate counters ────────────────────────────────────────────────────

    long countByStudentId(UUID studentId);

    long countByStudentIdAndVerdict(UUID studentId, Verdict verdict);

    // ── Contest-specific queries (used by RatingCalculationService) ───────────

    /** All submissions within a contest — loaded once for batch processing. */
    List<Submission> findByContestId(UUID contestId);

    /** Distinct student IDs who submitted at least once in a contest. */
    @Query("SELECT DISTINCT s.student.id FROM Submission s WHERE s.contest.id = :contestId")
    List<UUID> findDistinctParticipantIdsByContestId(@Param("contestId") UUID contestId);

    /**
     * Count WRONG submissions by a student on a specific problem in a contest.
     * Used to calculate penalty score before the first CORRECT attempt.
     */
    long countByStudentIdAndProblemIdAndContestIdAndVerdict(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);

    /**
     * First CORRECT submission by a student on a problem in a contest.
     * Used to determine the time bonus (earliest solve = highest bonus).
     */
    Optional<Submission> findFirstByStudentIdAndProblemIdAndContestIdAndVerdictOrderBySubmittedAtAsc(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);
}
