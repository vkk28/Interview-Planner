package com.interviewplanner.service;

import com.interviewplanner.model.Problem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Merges the GitHub problem list and the Tavily problem list into a single
 * de-duplicated, ranked list.
 *
 * Scoring rules:
 *   - GitHub-only   → score = 1
 *   - Tavily-only   → score = 3
 *   - Both sources  → score = 1 + 3 = 4  (appears in both → higher priority)
 *
 * The final list is sorted by frequencyScore descending so the most-reported
 * problems appear at the top (and thus on Day 1).
 */
public class ProblemScoringService {

    private static final Logger LOG = Logger.getLogger(ProblemScoringService.class.getName());

    /**
     * Merge and rank problems from two sources.
     *
     * @param githubProblems     problems fetched from GitHub
     * @param tavilyProblems     problems fetched from Tavily
     * @return merged, de-duplicated, score-sorted list (highest score first)
     */
    public List<Problem> mergeAndScore(List<Problem> githubProblems,
                                       List<Problem> tavilyProblems) {

        // Use a case-insensitive title key → accumulated Problem in insertion order
        Map<String, Problem> merged = new LinkedHashMap<>();

        // ── Pass 1: add all GitHub problems ───────────────────────────────────
        for (Problem p : githubProblems) {
            String key = normalise(p.getTitle());
            merged.put(key, new Problem(p.getTitle(), p.getSource(), p.getFrequencyScore()));
        }

        // ── Pass 2: add / merge Tavily problems ───────────────────────────
        for (Problem p : tavilyProblems) {
            String key = normalise(p.getTitle());

            if (merged.containsKey(key)) {
                // Problem appears in both datasets → combine scores
                Problem existing = merged.get(key);
                existing.setFrequencyScore(existing.getFrequencyScore() + p.getFrequencyScore());
                existing.setSource("github+tavily"); // annotate merged source
            } else {
                merged.put(key, new Problem(p.getTitle(), p.getSource(), p.getFrequencyScore()));
            }
        }

        // ── Sort descending by frequency score ────────────────────────────────
        List<Problem> ranked = new ArrayList<>(merged.values());
        ranked.sort((a, b) -> Integer.compare(b.getFrequencyScore(), a.getFrequencyScore()));

        LOG.info("[Scoring] Merged " + githubProblems.size() + " GitHub + " +
                 tavilyProblems.size() + " Tavily → " +
                 ranked.size() + " unique problems.");

        return ranked;
    }

    /**
     * Normalise a problem title for de-duplication purposes.
     * Lowercases, strips punctuation, collapses whitespace.
     */
    private String normalise(String title) {
        return title.toLowerCase()
                    .replaceAll("[^a-z0-9 ]", "")
                    .replaceAll("\\s+", " ")
                    .trim();
    }
}
