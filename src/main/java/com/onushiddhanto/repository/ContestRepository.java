package com.onushiddhanto.repository;

import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.enums.ContestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContestRepository extends JpaRepository<Contest, UUID> {

    List<Contest> findByStatus(ContestStatus status);
}
