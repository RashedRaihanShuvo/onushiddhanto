package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;

import java.util.UUID;

public record ProblemSummaryResponse(
        UUID id,
        String titleBangla,
        Category category,
        Difficulty difficulty,
        ProblemType problemType,
        int difficultyRating,
        ProblemStatus status,
        boolean solved
) {}
