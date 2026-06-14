package com.onushiddhanto.dto.request;

import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateProblemRequest(

        @NotBlank(message = "শিরোনাম আবশ্যক")
        @Size(max = 500, message = "শিরোনাম সর্বোচ্চ ৫০০ অক্ষর হতে পারে")
        String titleBangla,

        @NotBlank(message = "প্রশ্ন আবশ্যক")
        String questionBangla,

        String explanationBangla,

        @NotNull(message = "বিষয় (category) আবশ্যক")
        Category category,

        @NotNull(message = "কঠিনতা স্তর আবশ্যক")
        Difficulty difficulty,

        @NotNull(message = "সমস্যার ধরন আবশ্যক")
        ProblemType problemType,

        @Min(value = 800, message = "difficultyRating কমপক্ষে ৮০০ হতে হবে")
        @Max(value = 3500, message = "difficultyRating সর্বোচ্চ ৩৫০০ হতে পারে")
        int difficultyRating,

        @NotBlank(message = "সঠিক উত্তর আবশ্যক")
        @Size(max = 500, message = "সঠিক উত্তর সর্বোচ্চ ৫০০ অক্ষর হতে পারে")
        String correctAnswer,

        @Valid
        List<OptionRequest> options

) {
    public record OptionRequest(

            @NotBlank(message = "option key আবশ্যক")
            @Pattern(regexp = "[ABCD]", message = "option key অবশ্যই A, B, C অথবা D হতে হবে")
            String optionKey,

            @NotBlank(message = "option-এর বিষয়বস্তু আবশ্যক")
            String optionTextBangla
    ) {}
}
