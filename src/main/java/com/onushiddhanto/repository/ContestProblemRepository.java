package com.onushiddhanto.repository;

import com.onushiddhanto.entity.ContestProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContestProblemRepository extends JpaRepository<ContestProblem, UUID> {

    List<ContestProblem> findByContestIdOrderByProblemOrderAsc(UUID contestId);

    Optional<ContestProblem> findByContestIdAndProblemId(UUID contestId, UUID problemId);
}
