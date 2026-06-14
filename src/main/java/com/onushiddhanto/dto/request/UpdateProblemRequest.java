package com.onushiddhanto.dto.request;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateProblemRequest(

        @Size(max = 500, message = "শিরোনাম সর্বোচ্চ ৫০০ অক্ষর হতে পারে")
        String titleBangla,

        String questionBangla,

        String explanationBangla,

        Category category,

        Difficulty difficulty,

        ProblemType problemType,

        @Min(value = 800, message = "difficultyRating কমপক্ষে ৮০০ হতে হবে")
        @Max(value = 3500, message = "difficultyRating সর্বোচ্চ ৩৫০০ হতে পারে")
        Integer difficultyRating,

        @Size(max = 500, message = "সঠিক উত্তর সর্বোচ্চ ৫০০ অক্ষর হতে পারে")
        String correctAnswer,

        @Valid
        List<CreateProblemRequest.OptionRequest> options

) {}
