package com.interviewplanner.service;

import com.interviewplanner.config.AppConfig;
import com.interviewplanner.model.DailyPlan;
import com.interviewplanner.model.InterviewPlan;
import com.interviewplanner.model.InterviewRequest;
import com.interviewplanner.model.Problem;
import com.interviewplanner.util.DateUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


/**
 * Core scheduling service.
 *
 * Steps:
 *   1. Validate the request and calculate days remaining.
 *   2. Fetch + score problems (via ProblemFetcherService).
 *   3. Determine how many problems to assign per day.
 *   4. Distribute problems across days into DailyPlan objects.
 *   5. Return the assembled InterviewPlan.
 */
public class PlanGeneratorService {

    private static final Logger LOG = Logger.getLogger(PlanGeneratorService.class.getName());

    private final ProblemFetcherService fetcher;

    public PlanGeneratorService() {
        this.fetcher = new ProblemFetcherService();
    }

    /**
     * Generate a day-wise interview preparation plan.
     *
     * @param request validated InterviewRequest
     * @return fully populated InterviewPlan
     * @throws IllegalArgumentException on invalid dates
     */
    public InterviewPlan generate(InterviewRequest request) {
        String company = request.getCompany().trim();
        String role    = request.getRole().trim();

        // ── 1. Days remaining ─────────────────────────────────────────────────
        LocalDate interviewDate = DateUtils.parse(request.getInterviewDate());
        int daysRemaining       = DateUtils.daysUntil(interviewDate);

        LOG.info("[Planner] Generating plan for " + company +
                 " | " + role + " | days=" + daysRemaining);

        // ── 2. Fetch and score problems ───────────────────────────────────────
        List<Problem> rankedProblems = fetcher.fetchAndScore(company, role);

        if (rankedProblems.isEmpty()) {
            LOG.warning("[Planner] No problems found. Returning empty plan.");
            return new InterviewPlan(company, daysRemaining, 0, List.of());
        }

        // ── 3. Determine problems per day ─────────────────────────────────────
        int totalProblems  = rankedProblems.size();
        int problemsPerDay = (int) Math.ceil((double) totalProblems / daysRemaining);

        // Clamp to sensible bounds so the plan stays realistic
        problemsPerDay = Math.max(AppConfig.MIN_PROBLEMS_PER_DAY,
                         Math.min(AppConfig.MAX_PROBLEMS_PER_DAY, problemsPerDay));

        LOG.info("[Planner] total=" + totalProblems +
                 " problemsPerDay=" + problemsPerDay);

        // ── 4. Build daily schedule ───────────────────────────────────────────
        List<DailyPlan> schedule = new ArrayList<>();
        int index = 0;
        int day   = 1;

        while (index < totalProblems && day <= daysRemaining) {
            int end = Math.min(index + problemsPerDay, totalProblems);

            List<Problem> selection = new ArrayList<>(rankedProblems.subList(index, end));

            schedule.add(new DailyPlan(day, selection));
            index = end;
            day++;
        }

        LOG.info("[Planner] Generated " + schedule.size() + " day(s) of problems.");

        // ── 5. Assemble and return ────────────────────────────────────────────
        return new InterviewPlan(company, daysRemaining, problemsPerDay, schedule);
    }
}
