package com.onushiddhanto.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.onushiddhanto.enums.Category;

/**
 * Snapshot of a single rating change event.
 *
 * <p>{@code category} is null when this describes an overall rating update
 * (e.g. after a contest). When non-null it describes a category sub-rating change
 * triggered by a practice submission.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RatingUpdateResponse(
        int ratingBefore,
        int ratingAfter,
        int ratingDelta,
        Category category
) {

    public static RatingUpdateResponse overall(int before, int after) {
        return new RatingUpdateResponse(before, after, after - before, null);
    }

    public static RatingUpdateResponse forCategory(int before, int after, Category category) {
        return new RatingUpdateResponse(before, after, after - before, category);
    }
}
