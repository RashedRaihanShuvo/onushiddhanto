package com.onushiddhanto.repository;

import com.onushiddhanto.entity.ContestProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContestProblemRepository extends JpaRepository<ContestProblem, UUID> {

    List<ContestProblem> findByContestIdOrderByProblemOrderAsc(UUID contestId);

    Optional<ContestProblem> findByContestIdAndProblemId(UUID contestId, UUID problemId);

    int countByContestId(UUID contestId);

    boolean existsByContestIdAndProblemId(UUID contestId, UUID problemId);

    /** Fetches contest-problems together with full Problem data — avoids N+1 in leaderboard. */
    @Query("""
            SELECT cp FROM ContestProblem cp
            JOIN FETCH cp.problem
            WHERE cp.contest.id = :contestId
            ORDER BY cp.problemOrder ASC
            """)
    List<ContestProblem> findByContestIdWithProblem(@Param("contestId") UUID contestId);

    /** Max problem order in a contest — used when appending a new problem. */
    @Query("SELECT COALESCE(MAX(cp.problemOrder), 0) FROM ContestProblem cp WHERE cp.contest.id = :contestId")
    int findMaxProblemOrderByContestId(@Param("contestId") UUID contestId);
}
