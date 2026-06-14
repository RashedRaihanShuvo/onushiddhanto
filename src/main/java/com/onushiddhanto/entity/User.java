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

import java.time.Instant;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email",    columnList = "email",    unique = true),
                @Index(name = "idx_users_username", columnList = "username", unique = true)
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    public static final int DEFAULT_RATING = 1200;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    /** শ্রেণী (e.g. "Class 9", "HSC 1st Year") — optional at registration. */
    @Column(length = 100)
    private String grade;

    /** ইনস্টিটিউশনের নাম — optional at registration. */
    @Column(length = 200)
    private String institution;

    @Column(name = "overall_rating", nullable = false)
    @Builder.Default
    private int overallRating = DEFAULT_RATING;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    /** Consecutive failed login attempts since last success. Reset on success. */
    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    /**
     * When set and in the future, login is rejected with 423.
     * Auto-unlocks once this timestamp passes.
     */
    @Column(name = "account_locked_until")
    private Instant accountLockedUntil;
}
