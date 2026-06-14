package com.onushiddhanto.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ImprovementGraphResponse(
        List<RatingDataPoint> overallRating,
        Map<String, List<RatingDataPoint>> categoryRatings
) {

    public record RatingDataPoint(
            Instant recordedAt,
            int rating
    ) {}
}
