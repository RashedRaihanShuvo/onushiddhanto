package com.onushiddhanto.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddProblemToContestRequest(

        @NotNull(message = "সমস্যার ID দিতে হবে")
        UUID problemId,

        @Min(value = 0, message = "পয়েন্ট মান ঋণাত্মক হতে পারবে না")
        @Max(value = 10000, message = "পয়েন্ট মান সর্বোচ্চ ১০০০০")
        Integer pointValue
) {
    public int effectivePointValue() {
        return pointValue != null ? pointValue : 100;
    }
}
