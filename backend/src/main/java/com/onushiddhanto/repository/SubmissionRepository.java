package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.enums.Verdict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    List<Submission> findByContestId(UUID contestId);

    @Query("SELECT DISTINCT s.student.id FROM Submission s WHERE s.contest.id = :contestId")
    List<UUID> findDistinctParticipantIdsByContestId(@Param("contestId") UUID contestId);

    long countByStudentIdAndProblemIdAndContestIdAndVerdict(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);

    Optional<Submission> findFirstByStudentIdAndProblemIdAndContestIdAndVerdictOrderBySubmittedAtAsc(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);

    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.student
            JOIN FETCH s.problem
            WHERE s.contest.id = :contestId
            """)
    List<Submission> findByContestIdWithDetails(@Param("contestId") UUID contestId);

    @Query("""
            SELECT COUNT(DISTINCT s.problem.id) FROM Submission s
            WHERE s.contest.id = :contestId
              AND s.student.id = :studentId
              AND s.verdict = 'CORRECT'
            """)
    int countDistinctSolvedByStudentInContest(
            @Param("contestId") UUID contestId,
            @Param("studentId") UUID studentId
    );

    // ── Dashboard queries (phase 4) ───────────────────────────────────────────

    /** Recent submissions with problem eagerly fetched — avoids N+1 for dashboard. */
    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.problem
            WHERE s.student.id = :studentId
            ORDER BY s.submittedAt DESC
            """)
    List<Submission> findRecentWithProblem(@Param("studentId") UUID studentId, Pageable pageable);

    /** All submissions since a given instant — used for streak and 30-day activity. */
    @Query("""
            SELECT s FROM Submission s
            WHERE s.student.id = :studentId AND s.submittedAt >= :since
            ORDER BY s.submittedAt DESC
            """)
    List<Submission> findByStudentIdSince(
            @Param("studentId") UUID studentId,
            @Param("since") Instant since
    );

    /** Distinct problems solved per category — used for dashboard category breakdown. */
    @Query("""
            SELECT s.problem.category, COUNT(DISTINCT s.problem.id)
            FROM Submission s
            WHERE s.student.id = :studentId AND s.verdict = 'CORRECT'
            GROUP BY s.problem.category
            """)
    List<Object[]> countSolvedByCategory(@Param("studentId") UUID studentId);
}
