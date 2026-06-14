package com.onushiddhanto.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SubmissionStatsResponse(
        int totalSubmissions,
        int totalCorrect,
        int totalWrong,
        double accuracy,
        int uniqueProblemsSolved,
        Integer avgSolveTimeSeconds,
        int currentOverallRating,
        Map<String, Integer> categoryRatings
) {}
