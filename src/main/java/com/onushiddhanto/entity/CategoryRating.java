package com.onushiddhanto.entity;

import com.onushiddhanto.enums.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A student's current rating in a single problem category.
 *
 * <p>There is exactly one row per (student, category) pair, enforced by
 * {@code uq_category_rating_student_category}. The overall rating is stored
 * in {@link User#getOverallRating()} and is NOT duplicated here.</p>
 */
@Entity
@Table(
        name = "category_ratings",
        indexes = {
                @Index(name = "idx_category_ratings_student_id", columnList = "student_id"),
                @Index(name = "idx_category_ratings_category_rating",
                        columnList = "category, rating DESC")
        },
        uniqueConstraints = @UniqueConstraint(
                name = "uq_category_rating_student_category",
                columnNames = {"student_id", "category"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRating extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    @Column(nullable = false)
    @Builder.Default
    private int rating = 1200;
}
