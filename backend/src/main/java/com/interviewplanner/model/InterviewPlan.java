package com.interviewplanner.model;

import java.util.List;

/**
 * Full response payload returned by POST /generate-plan.
 *
 * Example JSON:
 * {
 *   "company":         "citi",
 *   "daysRemaining":   10,
 *   "problemsPerDay":  6,
 *   "schedule": [
 *     { "day": 1, "problems": ["Two Sum", "LRU Cache"] }
 *   ]
 * }
 */
public class InterviewPlan {

    private String          company;
    private int             daysRemaining;
    private int             problemsPerDay;
    private List<DailyPlan> schedule;

    // ── Constructors ─────────────────────────────────────────────────────────

    public InterviewPlan() {}

    public InterviewPlan(String company, int daysRemaining,
                         int problemsPerDay, List<DailyPlan> schedule) {
        this.company        = company;
        this.daysRemaining  = daysRemaining;
        this.problemsPerDay = problemsPerDay;
        this.schedule       = schedule;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String getCompany()             { return company; }
    public void   setCompany(String c)     { this.company = c; }

    public int  getDaysRemaining()         { return daysRemaining; }
    public void setDaysRemaining(int d)    { this.daysRemaining = d; }

    public int  getProblemsPerDay()        { return problemsPerDay; }
    public void setProblemsPerDay(int p)   { this.problemsPerDay = p; }

    public List<DailyPlan> getSchedule()              { return schedule; }
    public void            setSchedule(List<DailyPlan> s){ this.schedule = s; }
}
