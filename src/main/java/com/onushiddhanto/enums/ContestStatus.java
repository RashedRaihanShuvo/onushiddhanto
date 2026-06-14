package com.onushiddhanto.enums;

/**
 * Lifecycle state of a contest.
 *
 * <p>Persisted as a string column so the scheduler can run
 * {@code UPDATE contests SET status = 'LIVE' WHERE start_time <= NOW() AND status = 'UPCOMING'}
 * efficiently with an index on {@code (status, start_time)}.</p>
 */
public enum ContestStatus {
    UPCOMING,
    LIVE,
    ENDED
}
