package com.interviewplanner.model;

/**
 * Represents a single coding problem fetched from GitHub or Tavily.
 * The frequencyScore drives ranking – higher means the problem appears more
 * often in real interview reports.
 */
public class Problem {

    private String title;          // e.g. "Two Sum"
    private String source;         // "github" | "tavily"
    private int    frequencyScore; // cumulative score across sources

    // ── Constructors ─────────────────────────────────────────────────────────

    public Problem() {}

    public Problem(String title, String source, int frequencyScore) {
        this.title          = title;
        this.source         = source;
        this.frequencyScore = frequencyScore;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String getTitle()          { return title; }
    public void   setTitle(String t)  { this.title = t; }

    public String getSource()          { return source; }
    public void   setSource(String s)  { this.source = s; }

    public int  getFrequencyScore()       { return frequencyScore; }
    public void setFrequencyScore(int fs) { this.frequencyScore = fs; }

    @Override
    public String toString() {
        return "Problem{title='" + title + "', source='" + source +
               "', score=" + frequencyScore + "}";
    }
}
