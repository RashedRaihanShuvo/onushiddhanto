package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProblemResponse(
        UUID id,
        String titleBangla,
        String questionBangla,
        String explanationBangla,
        Category category,
        Difficulty difficulty,
        ProblemType problemType,
        int difficultyRating,
        List<ProblemOptionResponse> options,
        boolean solved,
        Instant createdAt
) {}
