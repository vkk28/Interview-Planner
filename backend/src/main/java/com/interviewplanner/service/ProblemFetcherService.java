package com.interviewplanner.service;

import com.interviewplanner.model.Problem;

import java.util.List;
import java.util.logging.Logger;

/**
 * Orchestrates problem fetching from all sources (GitHub + Tavily)
 * and delegates scoring/merging to ProblemScoringService.
 *
 * By isolating the orchestration here we keep PlanGeneratorService focused
 * purely on scheduling logic.
 */
public class ProblemFetcherService {

    private static final Logger LOG = Logger.getLogger(ProblemFetcherService.class.getName());

    private final GithubProblemService    githubService;
    private final TavilyService           tavilyService;
    private final ProblemScoringService   scoringService;

    public ProblemFetcherService() {
        this.githubService     = new GithubProblemService();
        this.tavilyService     = new TavilyService();
        this.scoringService    = new ProblemScoringService();
    }

    /**
     * Fetch problems from both sources, merge, score, and return a ranked list.
     *
     * @param company target company
     * @param role    target role (used only by Tavily)
     * @return ranked list of de-duplicated problems (highest score first)
     */
    public List<Problem> fetchAndScore(String company, String role) {
        LOG.info("[Fetcher] Starting fetch for company=" + company + " role=" + role);

        // ── Fetch from each source (failures return empty lists, not exceptions) ──
        List<Problem> githubProblems     = githubService.fetchProblems(company);
        List<Problem> tavilyProblems = tavilyService.fetchProblems(company, role);

        LOG.info("[Fetcher] GitHub=" + githubProblems.size() +
                 " Tavily=" + tavilyProblems.size());

        // ── Merge + rank ──────────────────────────────────────────────────────
        return scoringService.mergeAndScore(githubProblems, tavilyProblems);
    }
}
