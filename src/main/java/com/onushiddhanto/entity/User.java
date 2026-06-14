package com.onushiddhanto.entity;

import com.onushiddhanto.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A platform user (Admin, Problem Setter, or Student).
 *
 * <p>The password is never stored in plain text — only a BCrypt hash is
 * persisted in {@link #passwordHash}.</p>
 */
@Entity
@Table(
        name = "users",
        indexes = @Index(name = "idx_users_email", columnList = "email", unique = true)
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    /** Default starting rating for a new student (Codeforces-style). */
    public static final int DEFAULT_RATING = 1200;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    /** Overall rating across all categories. */
    @Column(name = "overall_rating", nullable = false)
    @Builder.Default
    private int overallRating = DEFAULT_RATING;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;
}
