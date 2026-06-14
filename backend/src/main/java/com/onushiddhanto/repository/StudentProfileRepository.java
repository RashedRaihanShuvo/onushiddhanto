package com.onushiddhanto.repository;

import com.onushiddhanto.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {

    Optional<StudentProfile> findByStudentId(UUID studentId);

    List<StudentProfile> findByStudentIdIn(Collection<UUID> studentIds);
}
