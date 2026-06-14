package com.onushiddhanto.dto.response;

import java.time.LocalDate;
import java.util.List;

public record ActivitySummaryResponse(
        List<DayActivity> activities,
        int totalDaysActive,
        int totalSubmissions,
        int totalCorrect
) {

    public record DayActivity(
            LocalDate date,
            int submissions,
            int correct
    ) {}
}
