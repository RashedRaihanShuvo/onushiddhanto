package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.enums.ProblemStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface ProblemRepository extends JpaRepository<Problem, UUID>, JpaSpecificationExecutor<Problem> {

    /**
     * Candidates for recommendation / random pick — no exclusion list.
     * Caller shuffles in Java to introduce the random factor.
     */
    @Query("""
            SELECT p FROM Problem p
            WHERE p.status = :status AND p.active = true
              AND p.difficultyRating BETWEEN :minRating AND :maxRating
            """)
    List<Problem> findEligibleInRange(
            @Param("status") ProblemStatus status,
            @Param("minRating") int minRating,
            @Param("maxRating") int maxRating,
            Pageable pageable
    );

    /**
     * Candidates for recommendation / random pick — excluding already-solved problems.
     * Only call this when {@code excludedIds} is non-empty to avoid SQL errors.
     */
    @Query("""
            SELECT p FROM Problem p
            WHERE p.status = :status AND p.active = true
              AND p.difficultyRating BETWEEN :minRating AND :maxRating
              AND p.id NOT IN :excludedIds
            """)
    List<Problem> findEligibleExcluding(
            @Param("status") ProblemStatus status,
            @Param("minRating") int minRating,
            @Param("maxRating") int maxRating,
            @Param("excludedIds") List<UUID> excludedIds,
            Pageable pageable
    );
}
