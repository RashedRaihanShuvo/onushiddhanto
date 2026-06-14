package com.onushiddhanto.util;

/**
 * Elo-style rating helpers for the platform's problem-solving ladder.
 *
 * <p>Formula: Δrating = K × (actual − expected)
 * where expected = 1 / (1 + 10^((problemRating − playerRating) / 400))</p>
 */
public final class RatingUtil {

    public static final int DEFAULT_RATING = 1200;
    public static final int MIN_RATING = 0;

    private static final int K_FACTOR = 32;
    private static final double ELO_DIVISOR = 400.0;

    private RatingUtil() {}

    /**
     * Computes the new rating after a single problem attempt.
     *
     * @param currentRating the player's current rating
     * @param problemRating the problem's difficulty rating
     * @param solved        {@code true} if the student solved the problem
     * @return the updated rating (never below {@link #MIN_RATING})
     */
    public static int computeNewRating(int currentRating, int problemRating, boolean solved) {
        double expected = expectedScore(currentRating, problemRating);
        double actual = solved ? 1.0 : 0.0;
        int delta = (int) Math.round(K_FACTOR * (actual - expected));
        return Math.max(MIN_RATING, currentRating + delta);
    }

    /**
     * Returns the rating delta without applying it — useful for previewing
     * what a submission would earn or cost before committing.
     */
    public static int computeDelta(int currentRating, int problemRating, boolean solved) {
        double expected = expectedScore(currentRating, problemRating);
        double actual = solved ? 1.0 : 0.0;
        return (int) Math.round(K_FACTOR * (actual - expected));
    }

    /**
     * Probability that a player with {@code playerRating} solves a problem
     * rated {@code problemRating}, modelled as an Elo expected score.
     */
    public static double expectedScore(int playerRating, int problemRating) {
        return 1.0 / (1.0 + Math.pow(10.0, (problemRating - playerRating) / ELO_DIVISOR));
    }
}
