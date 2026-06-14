package com.onushiddhanto.repository;

import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    // ── Leaderboard / rank queries ────────────────────────────────────────────

    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.overallRating DESC")
    Page<User> findStudentsByRatingDesc(@Param("role") Role role, Pageable pageable);

    long countByRole(Role role);

    long countByRoleAndOverallRatingGreaterThan(Role role, int overallRating);
}
