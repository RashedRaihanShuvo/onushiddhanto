package com.onushiddhanto.enums;

/**
 * Distinguishes how a problem is answered.
 *
 * <ul>
 *   <li>{@link #MCQ} — four fixed options (A/B/C/D); student picks one.</li>
 *   <li>{@link #SHORT_ANSWER} — student enters a free-text answer (number, word, etc.).</li>
 * </ul>
 */
public enum ProblemType {
    MCQ,
    SHORT_ANSWER
}
