package com.onushiddhanto.enums;

/**
 * Full lifecycle of a contest.
 *
 * <p>State machine: DRAFT → SCHEDULED → LIVE → ENDED → RATED
 * (DRAFT may also be cancelled/deleted before reaching SCHEDULED)</p>
 *
 * <p>Persisted as a VARCHAR column so the scheduler can use the
 * {@code idx_contests_status_start} index for efficient bulk transitions.</p>
 */
public enum ContestStatus {

    /** Created by admin; not yet visible to the public. */
    DRAFT,

    /** Admin has set a start time and published it; participants can register. */
    SCHEDULED,

    /** Contest is actively running. */
    LIVE,

    /** Contest time has elapsed; rating calculation pending. */
    ENDED,

    /** Rating calculation complete; final standings frozen. */
    RATED
}
