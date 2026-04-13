package com.interviewplanner.service;

import com.interviewplanner.config.AppConfig;
import com.interviewplanner.model.Problem;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Fetches company-specific LeetCode problems from the public GitHub repository:
 * https://github.com/snehasishroy/leetcode-companywise-interview-questions
 *
 * The README.md files in each company folder list problems in Markdown table format.
 * We parse the problem titles out of those tables.
 */
public class GithubProblemService {

    private static final Logger LOG = Logger.getLogger(GithubProblemService.class.getName());

    // We'll parse the CSV manually because it's simpler. 
    // Format usually: ID, Title, Title Slug, Problem URL, Acceptance Rate, Frequency...

    private final HttpClient httpClient;

    public GithubProblemService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Fetch and parse problems for the given company.
     *
     * @param company lowercase company name matching the folder name in the repo
     * @return list of Problem objects with source="github" and frequencyScore=1
     */
    public List<Problem> fetchProblems(String company) {
        // The repository stores data in CSV files now! E.g. "thirty-days.csv"
        String url = AppConfig.GITHUB_BASE_URL + company.toLowerCase() + "/thirty-days.csv";
        LOG.info("[GitHub] Fetching problems from: " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                LOG.warning("[GitHub] Company folder or CSV not found for: " + company +
                            ". The company may not exist in the repo or lacks thirty-days.csv");
                return List.of(); // graceful empty result
            }

            if (response.statusCode() != 200) {
                LOG.warning("[GitHub] Unexpected status " + response.statusCode() +
                            " for company: " + company);
                return List.of();
            }

            List<Problem> problems = parseProblems(response.body());
            LOG.info("[GitHub] Parsed " + problems.size() + " problems for: " + company);
            return problems;

        } catch (Exception e) {
            LOG.severe("[GitHub] Error fetching problems for " + company + ": " + e.getMessage());
            return List.of(); // return empty rather than crash the whole request
        }
    }

    /**
     * Extract problem titles from a CSV file.
     * Expects rows where index 1 or 2 is the Title. The format is:
     * ID,Title,Title Slug,Problem URL...
     */
    private List<Problem> parseProblems(String csvContent) {
        List<Problem> problems = new ArrayList<>();
        
        String[] lines = csvContent.split("\\r?\\n");
        // Skip header if it exists
        boolean isFirst = true;
        for (String line : lines) {
            if (isFirst) {
                isFirst = false;
                continue;
            }
            if (line.trim().isEmpty()) continue;
            
            // Basic CSV split, ignoring commas inside quotes
            String[] tokens = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            if (tokens.length >= 3) {
                // Title is the 3rd column (index 2) in ID,URL,Title,...
                String title = tokens[2].replace("\"", "").trim();
                if (!title.isEmpty()) {
                    problems.add(new Problem(title, "github", 1));
                }
            }
        }

        return problems;
    }
}
