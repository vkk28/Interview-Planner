package com.interviewplanner.model;

import java.util.List;

/**
 * Represents the set of problems assigned to a single preparation day.
 */
public class DailyPlan {

    private int          day;      // 1-based day index
    private List<Problem> problems; // ordered list of problems

    // ── Constructors ─────────────────────────────────────────────────────────

    public DailyPlan() {}

    public DailyPlan(int day, List<Problem> problems) {
        this.day      = day;
        this.problems = problems;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public int  getDay()             { return day; }
    public void setDay(int d)        { this.day = d; }

    public List<Problem> getProblems()             { return problems; }
    public void         setProblems(List<Problem> p){ this.problems = p; }
}
