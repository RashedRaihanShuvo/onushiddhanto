package com.onushiddhanto.dto.response;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProblemDetailResponse(
        UUID id,
        String titleBangla,
        String questionBangla,
        String explanationBangla,
        Category category,
        Difficulty difficulty,
        ProblemType problemType,
        int difficultyRating,
        String correctAnswer,
        ProblemStatus status,
        boolean active,
        List<ProblemAdminOptionResponse> options,
        UUID createdById,
        String createdByName,
        Instant createdAt,
        Instant updatedAt
) {}
