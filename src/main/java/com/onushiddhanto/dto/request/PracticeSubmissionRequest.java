package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record PracticeSubmissionRequest(

        @NotNull(message = "সমস্যার ID আবশ্যক")
        UUID problemId,

        @NotBlank(message = "উত্তর আবশ্যক")
        @Size(max = 1000, message = "উত্তর ১০০০ অক্ষরের বেশি হতে পারবে না")
        String submittedAnswer,

        @Min(value = 0, message = "সময় ০ সেকেন্ডের কম হতে পারবে না")
        int timeTakenSeconds
) {}
