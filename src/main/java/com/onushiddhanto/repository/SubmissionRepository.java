package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Submission;
import com.onushiddhanto.enums.Verdict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    @Query("""
            SELECT DISTINCT s.problem.id FROM Submission s
            WHERE s.student.id = :studentId AND s.verdict = :verdict
            """)
    List<UUID> findProblemIdsByStudentIdAndVerdict(
            @Param("studentId") UUID studentId,
            @Param("verdict") Verdict verdict
    );

    boolean existsByStudentIdAndProblemIdAndVerdict(UUID studentId, UUID problemId, Verdict verdict);
}
