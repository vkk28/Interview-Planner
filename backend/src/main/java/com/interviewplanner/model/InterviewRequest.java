package com.interviewplanner.model;

/**
 * Incoming request body for POST /generate-plan.
 *
 * Expected JSON shape:
 * {
 *   "company":       "citi",
 *   "role":          "software engineer",
 *   "interviewDate": "2026-04-30"
 * }
 */
public class InterviewRequest {

    private String company;
    private String role;
    private String interviewDate; // ISO-8601: yyyy-MM-dd

    // ── Constructors ─────────────────────────────────────────────────────────

    public InterviewRequest() {}

    public InterviewRequest(String company, String role, String interviewDate) {
        this.company       = company;
        this.role          = role;
        this.interviewDate = interviewDate;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String getCompany()             { return company; }
    public void   setCompany(String c)     { this.company = c; }

    public String getRole()                { return role; }
    public void   setRole(String r)        { this.role = r; }

    public String getInterviewDate()       { return interviewDate; }
    public void   setInterviewDate(String d){ this.interviewDate = d; }
}
