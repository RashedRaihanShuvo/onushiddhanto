package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.ProblemSummaryResponse;

import java.util.List;

public interface RecommendationService {

    /**
     * Returns up to {@code limit} personalized problem recommendations for the student.
     *
     * <p>Algorithm:
     * <ol>
     *   <li>Problems are drawn from the student's overall rating ± 200 range per category.</li>
     *   <li>Categories where the student's rating lags behind their overall rating are weighted
     *       more heavily so they receive more suggestions.</li>
     *   <li>Already-solved problems are excluded.</li>
     *   <li>Results are shuffled so successive calls return different orderings.</li>
     * </ol>
     */
    List<ProblemSummaryResponse> getRecommendations(String studentEmail, int limit);
}
