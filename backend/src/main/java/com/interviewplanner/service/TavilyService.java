package com.interviewplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewplanner.config.AppConfig;
import com.interviewplanner.model.Problem;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Uses the Tavily API to discover recently asked
 * interview questions for a given company and role.
 *
 * Results are cached in-memory for 24 hours (configurable via AppConfig)
 * to avoid redundant API calls for the same company+role combination.
 */
public class TavilyService {

    private static final Logger LOG = Logger.getLogger(TavilyService.class.getName());

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Cache key → CacheEntry mapping, keyed by "company::role". */
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private final HttpClient httpClient;

    // Looks for numbered or bullet list items that mention a LeetCode-style problem title
    private static final Pattern LIST_ITEM_PATTERN =
            Pattern.compile("(?m)^\\s*(?:\\d+\\.|[-*])\\s+([A-Z][^\\n]{3,80})");

    public TavilyService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Fetch recently asked problems for the given company and role.
     * Results are cached for 24 hours per AppConfig.CACHE_DURATION_MS.
     *
     * @param company target company (e.g. "citi")
     * @param role    target role   (e.g. "software engineer")
     * @return list of Problem objects with source="tavily" and frequencyScore=3
     */
    public List<Problem> fetchProblems(String company, String role) {
        String cacheKey = company.toLowerCase() + "::" + role.toLowerCase();

        // ── Cache check ───────────────────────────────────────────────────────
        CacheEntry cached = cache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            LOG.info("[Tavily] Cache hit for: " + cacheKey);
            return cached.problems;
        }

        // ── API call ──────────────────────────────────────────────────────────
        LOG.info("[Tavily] Fetching problems for: " + company + " / " + role);

        if (AppConfig.TAVILY_API_KEY.startsWith("YOUR_")) {
            LOG.warning("[Tavily] No API key configured. " +
                        "Set TAVILY_API_KEY environment variable. Returning empty list.");
            return List.of();
        }

        try {
            String prompt = buildPrompt(company, role);
            String requestBody = buildRequestBody(prompt);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.TAVILY_API_URL))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    // Note: Tavily uses the API key in the JSON body.
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                LOG.warning("[Tavily] API returned status " + response.statusCode() +
                            ": " + response.body());
                return List.of();
            }

            String content = extractContent(response.body());
            List<Problem> problems = parseProblems(content);

            LOG.info("[Tavily] Parsed " + problems.size() + " problems.");

            // ── Store in cache ────────────────────────────────────────────────
            cache.put(cacheKey, new CacheEntry(problems));

            return problems;

        } catch (Exception e) {
            LOG.severe("[Tavily] Error: " + e.getMessage());
            return List.of();
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Build the natural-language prompt sent to Tavily.
     */
    private String buildPrompt(String company, String role) {
        return "Find the most highly reported and recently asked (2024-2026) LeetCode algorithms/data structures interview questions for " +
               company + " " + role + " roles. " +
               "Return EXACTLY a numbered list of 15 problem titles. Do NOT return a paragraph or explanation. " +
               "Format each line strictly as '1. Problem Name'.";
    }

    /** Build the JSON body for the Tavily API request. */
    private String buildRequestBody(String query) throws Exception {
        Map<String, Object> body = Map.of(
                "api_key", AppConfig.TAVILY_API_KEY,
                "query", query,
                "search_depth", "advanced",
                "include_answer", true
        );
        return MAPPER.writeValueAsString(body);
    }

    /** Pull the answer text from the Tavily API JSON response. */
    private String extractContent(String responseBody) throws Exception {
        JsonNode root = MAPPER.readTree(responseBody);
        return root.path("answer").asText("");
    }

    /**
     * Parse LeetCode problem titles from the model's text response.
     * Handles numbered lists (1. Two Sum) and bullet lists (- Two Sum).
     */
    private List<Problem> parseProblems(String text) {
        List<Problem> problems = new ArrayList<>();
        Matcher matcher = LIST_ITEM_PATTERN.matcher(text);

        while (matcher.find()) {
            String raw = matcher.group(1).trim();

            // Strip trailing punctuation, markdown bold/italic markers, etc.
            raw = raw.replaceAll("[*_`]", "")
                     .replaceAll("[.,:;!?]+$", "")
                     .trim();

            // Skip very short or obviously non-problem lines
            if (raw.length() > 3 && !raw.startsWith("http")) {
                problems.add(new Problem(raw, "tavily", 3));
            }
        }

        return problems;
    }

    // ── Inner cache record ────────────────────────────────────────────────────

    private static class CacheEntry {
        final List<Problem> problems;
        final long          createdAt;

        CacheEntry(List<Problem> problems) {
            this.problems  = problems;
            this.createdAt = System.currentTimeMillis();
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createdAt > AppConfig.CACHE_DURATION_MS;
        }
    }
}
