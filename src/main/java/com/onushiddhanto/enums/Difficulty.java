package com.onushiddhanto.enums;

/**
 * Problem difficulty bands, used by the recommendation algorithm to match
 * problems to a student's current rating (Codeforces-style).
 */
public enum Difficulty {

    BEGINNER("শিক্ষানবিশ", 800),
    EASY("সহজ", 1000),
    MEDIUM("মাঝারি", 1300),
    HARD("কঠিন", 1600),
    EXPERT("দক্ষ", 1900);

    private final String banglaName;

    /** Approximate rating threshold this band starts at. */
    private final int ratingFloor;

    Difficulty(String banglaName, int ratingFloor) {
        this.banglaName = banglaName;
        this.ratingFloor = ratingFloor;
    }

    public String getBanglaName() {
        return banglaName;
    }

    public int getRatingFloor() {
        return ratingFloor;
    }
}
