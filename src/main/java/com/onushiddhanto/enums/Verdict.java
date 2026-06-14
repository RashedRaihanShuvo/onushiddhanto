package com.onushiddhanto.enums;

/**
 * Outcome of a single submission attempt.
 *
 * <ul>
 *   <li>{@link #CORRECT} — answer matched; positive rating delta applied.</li>
 *   <li>{@link #WRONG}   — answer did not match; negative delta applied.</li>
 *   <li>{@link #SKIPPED} — student explicitly skipped (contest context); no delta.</li>
 * </ul>
 */
public enum Verdict {
    CORRECT,
    WRONG,
    SKIPPED
}
