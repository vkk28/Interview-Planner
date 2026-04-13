package com.interviewplanner.handler;

import com.interviewplanner.model.InterviewPlan;
import com.interviewplanner.model.InterviewRequest;
import com.interviewplanner.service.PlanGeneratorService;
import com.interviewplanner.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.logging.Logger;

/**
 * HTTP handler for the /generate-plan endpoint.
 *
 * Accepts:  POST /generate-plan   (JSON body: InterviewRequest)
 * Returns:  200 OK                (JSON body: InterviewPlan)
 *           400 Bad Request       (JSON body: { "error": "..." })
 *           405 Method Not Allowed
 *           500 Internal Server Error
 */
public class PlanHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(PlanHandler.class.getName());

    private final PlanGeneratorService planGeneratorService;

    public PlanHandler() {
        this.planGeneratorService = new PlanGeneratorService();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // ── Only POST is accepted ─────────────────────────────────────────────
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method Not Allowed. Use POST.");
            return;
        }

        String requestBody = null;
        try {
            // ── 1. Read request body ──────────────────────────────────────────
            try (InputStream is = exchange.getRequestBody()) {
                requestBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }

            if (requestBody == null || requestBody.isBlank()) {
                sendError(exchange, 400, "Request body is empty.");
                return;
            }

            LOG.info("[PlanHandler] Received body: " + requestBody);

            // ── 2. Deserialise → InterviewRequest ─────────────────────────────
            InterviewRequest req = JsonUtil.fromJson(requestBody, InterviewRequest.class);

            // ── 3. Validate required fields ───────────────────────────────────
            if (isBlank(req.getCompany())) {
                sendError(exchange, 400, "'company' field is required.");
                return;
            }
            if (isBlank(req.getRole())) {
                sendError(exchange, 400, "'role' field is required.");
                return;
            }
            if (isBlank(req.getInterviewDate())) {
                sendError(exchange, 400, "'interviewDate' field is required (yyyy-MM-dd).");
                return;
            }

            // ── 4. Generate plan ──────────────────────────────────────────────
            InterviewPlan plan = planGeneratorService.generate(req);

            // ── 5. Return JSON response ───────────────────────────────────────
            sendJson(exchange, 200, JsonUtil.toJson(plan));

        } catch (IllegalArgumentException e) {
            // Validation errors (e.g. date in the past, invalid format)
            LOG.warning("[PlanHandler] Validation error: " + e.getMessage());
            sendError(exchange, 400, e.getMessage());

        } catch (Exception e) {
            LOG.severe("[PlanHandler] Unexpected error: " + e.getMessage());
            sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    // ── Response helpers ──────────────────────────────────────────────────────

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        try {
            String json = JsonUtil.toJson(Map.of("error", message));
            sendJson(exchange, status, json);
        } catch (Exception e) {
            // Fallback if JSON serialisation itself fails
            byte[] bytes = ("{\"error\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
