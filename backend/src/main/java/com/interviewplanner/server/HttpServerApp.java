package com.interviewplanner.server;

import com.interviewplanner.config.AppConfig;
import com.interviewplanner.handler.PlanHandler;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Application entry point.
 *
 * Starts a Java built-in HTTP server on port 8080 and registers:
 *   POST /generate-plan  →  PlanHandler
 *   GET  /health         →  inline health check
 *
 * Uses a fixed thread pool of 10 threads to handle concurrent requests.
 *
 * Run:
 *   java -jar interview-planner.jar
 *
 * Or with API key:
 *   TAVILY_API_KEY=tvly-xxx java -jar interview-planner.jar
 */
public class HttpServerApp {

    private static final Logger LOG = Logger.getLogger(HttpServerApp.class.getName());

    public static void main(String[] args) throws IOException {
        configureLogging();

        // ── Create HTTP server bound to all interfaces on the configured port ──
        HttpServer server = HttpServer.create(
                new InetSocketAddress(AppConfig.SERVER_PORT), 0);

        // ── Register route handlers with CORS support ──────────────────────────
        var planContext   = server.createContext("/generate-plan", new PlanHandler());
        var healthContext = server.createContext("/health",        new HealthHandler());

        CorsFilter corsFilter = new CorsFilter();
        planContext.getFilters().add(corsFilter);
        healthContext.getFilters().add(corsFilter);

        // ── Thread pool executor (10 threads for concurrent request handling) ──
        server.setExecutor(Executors.newFixedThreadPool(AppConfig.THREAD_POOL_SIZE));

        server.start();

        LOG.info("=============================================================");
        LOG.info("  Interview Prep Planner is running on port " + AppConfig.SERVER_PORT);
        LOG.info("  POST http://localhost:" + AppConfig.SERVER_PORT + "/generate-plan");
        LOG.info("  GET  http://localhost:" + AppConfig.SERVER_PORT + "/health");
        LOG.info("=============================================================");
    }

    // ── Health check handler (inline – no separate file needed) ──────────────

    static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{\"status\":\"UP\"}";
            byte[] bytes    = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    // ── Logging configuration ─────────────────────────────────────────────────

    private static void configureLogging() {
        Logger root = Logger.getLogger("");
        root.setLevel(Level.INFO);

        // Replace default handler with a cleaner console handler
        for (var h : root.getHandlers()) root.removeHandler(h);

        ConsoleHandler ch = new ConsoleHandler();
        ch.setLevel(Level.INFO);
        ch.setFormatter(new SimpleFormatter());
        root.addHandler(ch);
    }
}
