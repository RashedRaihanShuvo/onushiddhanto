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

    long countByStudentIdAndProblemIdAndContestIdAndVerdict(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);

    Optional<Submission> findFirstByStudentIdAndProblemIdAndContestIdAndVerdictOrderBySubmittedAtAsc(
            UUID studentId, UUID problemId, UUID contestId, Verdict verdict);

    // ── Leaderboard query (phase 3) ───────────────────────────────────────────

    /**
     * Loads all submissions for a contest with student and problem eagerly fetched.
     * Avoids N+1 queries when computing the in-memory leaderboard for 1000+ participants.
     */
    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.student
            JOIN FETCH s.problem
            WHERE s.contest.id = :contestId
            """)
    List<Submission> findByContestIdWithDetails(@Param("contestId") UUID contestId);

    /** How many times a student correctly solved problems in a contest. */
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
}
