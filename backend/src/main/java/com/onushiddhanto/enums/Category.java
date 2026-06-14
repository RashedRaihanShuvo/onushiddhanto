package com.onushiddhanto.enums;

/**
 * Core problem categories of the platform. Each student carries a separate
 * category-wise sub-rating in addition to an overall rating.
 *
 * <p>Mirrors the "Core Modules &amp; Topics" section of the project proposal.</p>
 */
public enum Category {

    /** গাণিতিক যুক্তি ও ধারা — patterns, arithmetic/geometric/Fibonacci series. */
    MATHEMATICAL_LOGIC("গাণিতিক যুক্তি ও ধারা"),

    /** জ্যামিতিক বিশ্লেষণ ও অনুসিদ্ধান্ত — geometric deduction and corollaries. */
    GEOMETRIC_ANALYSIS("জ্যামিতিক বিশ্লেষণ ও অনুসিদ্ধান্ত"),

    /** অ্যালগরিদমিক চিন্তাধারা — logic puzzles, grids, decomposition. */
    ALGORITHMIC_THINKING("অ্যালগরিদমিক চিন্তাধারা"),

    /** উপাত্ত বিশ্লেষণ — graphs, charts and data tables interpretation. */
    DATA_INTERPRETATION("উপাত্ত বিশ্লেষণ"),

    /** মানসিক দক্ষতা — direction/distance, relations, Venn diagrams. */
    MENTAL_ABILITY("মানসিক দক্ষতা");

    private final String banglaName;

    Category(String banglaName) {
        this.banglaName = banglaName;
    }

    /** Human-readable Bangla label for UI display. */
    public String getBanglaName() {
        return banglaName;
    }
}
