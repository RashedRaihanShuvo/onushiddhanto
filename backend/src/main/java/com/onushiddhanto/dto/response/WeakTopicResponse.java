package com.onushiddhanto.dto.response;

public record WeakTopicResponse(
        String category,
        String banglaName,
        int categoryRating,
        int overallRating,
        int gap
) {
}
