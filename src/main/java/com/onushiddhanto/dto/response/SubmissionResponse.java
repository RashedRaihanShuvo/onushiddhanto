package com.onushiddhanto.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.onushiddhanto.enums.Verdict;

import java.time.Instant;
import java.util.UUID;

/**
 * Returned immediately after any submission attempt.
 *
 * <p>For practice submissions: {@code ratingUpdate} reflects the category
 * sub-rating change (overall rating is unaffected by practice). For contest
 * submissions: {@code ratingUpdate} is null — it is populated in bulk after
 * the contest ends via the calculate-ratings endpoint.</p>
 *
 * <p>{@code correctAnswer} and {@code explanationBangla} are always returned
 * so the student can learn from both correct and wrong attempts.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SubmissionResponse(
        UUID submissionId,
        UUID problemId,
        String problemTitle,
        UUID contestId,
        Verdict verdict,
        String submittedAnswer,
        String correctAnswer,
        String explanationBangla,
        int timeTakenSeconds,
        boolean isPractice,
        RatingUpdateResponse ratingUpdate,
        Instant submittedAt
) {

    public static SubmissionResponse of(
            UUID submissionId,
            UUID problemId,
            String problemTitle,
            UUID contestId,
            Verdict verdict,
            String submittedAnswer,
            String correctAnswer,
            String explanationBangla,
            int timeTakenSeconds,
            boolean isPractice,
            RatingUpdateResponse ratingUpdate,
            Instant submittedAt
    ) {
        return new SubmissionResponse(
                submissionId, problemId, problemTitle, contestId,
                verdict, submittedAnswer, correctAnswer, explanationBangla,
                timeTakenSeconds, isPractice, ratingUpdate, submittedAt
        );
    }
}
