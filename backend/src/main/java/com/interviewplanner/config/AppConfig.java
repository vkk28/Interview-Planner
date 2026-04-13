package com.interviewplanner.config;

/**
 * Central configuration for the application.
 * API keys and tunable constants are read from environment variables,
 * with sensible defaults for local development.
 */
public class AppConfig {

    // ── Server ──────────────────────────────────────────────────────────────
    public static final int SERVER_PORT = 8080;
    public static final int THREAD_POOL_SIZE = 10;

    // ── Tavily API ───────────────────────────────────────────────────────
    /**
     * Set the TAVILY_API_KEY environment variable before running.
     * Example:  export TAVILY_API_KEY=tvly-xxxxxxxxxxxxxxxx
     */
    public static final String TAVILY_API_KEY =
            System.getenv("TAVILY_API_KEY") != null
                    ? System.getenv("TAVILY_API_KEY")
                    : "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";

    public static final String TAVILY_API_URL =
            "https://api.tavily.com/search";

    // ── GitHub raw content base URL ──────────────────────────────────────────
    public static final String GITHUB_BASE_URL =
            "https://raw.githubusercontent.com/snehasishroy/" +
            "leetcode-companywise-interview-questions/master/";

    // ── Scheduling constants ─────────────────────────────────────────────────
    /** Maximum problems assigned per day so the plan stays realistic. */
    public static final int MAX_PROBLEMS_PER_DAY = 10;

    /** Minimum problems assigned per day. */
    public static final int MIN_PROBLEMS_PER_DAY = 3;

    // ── Cache ────────────────────────────────────────────────────────────────
    /** How long (in milliseconds) cached Tavily results are kept. */
    public static final long CACHE_DURATION_MS = 24L * 60 * 60 * 1000; // 24 hours

    private AppConfig() { /* static utility class – no instantiation */ }
}
