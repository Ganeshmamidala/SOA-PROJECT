package com.resolvenow.apigateway.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class HomeController {

    private static final String HTML_PAGE = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>ResolveNow Gateway - Server Running</title>
            <style>
                body {
                    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                    background: #0f172a;
                    color: #f8fafc;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    height: 100vh;
                    margin: 0;
                }
                .card {
                    background: #1e293b;
                    padding: 2.5rem 3rem;
                    border-radius: 16px;
                    box-shadow: 0 20px 40px rgba(0,0,0,0.5);
                    text-align: center;
                    max-width: 540px;
                    border: 1px solid #334155;
                }
                .badge {
                    display: inline-block;
                    background: #10b981;
                    color: #042f2e;
                    padding: 8px 18px;
                    border-radius: 9999px;
                    font-weight: 700;
                    font-size: 0.875rem;
                    margin-bottom: 1.25rem;
                    letter-spacing: 0.05em;
                }
                h1 {
                    margin: 0 0 0.5rem 0;
                    font-size: 2rem;
                    color: #ffffff;
                }
                p {
                    color: #94a3b8;
                    font-size: 1.05rem;
                    line-height: 1.5;
                    margin-bottom: 1.75rem;
                }
                .details {
                    background: #0f172a;
                    padding: 1.25rem;
                    border-radius: 10px;
                    text-align: left;
                    font-family: ui-monospace, Menlo, Monaco, Consolas, monospace;
                    font-size: 0.875rem;
                    color: #38bdf8;
                    line-height: 1.8;
                    border: 1px solid #334155;
                }
                .status-line {
                    color: #4ade80;
                    font-weight: bold;
                }
            </style>
        </head>
        <body>
            <div class="card">
                <span class="badge">&#9679; 200 OK - SERVER RUNNING</span>
                <h1>ResolveNow API Gateway</h1>
                <p>Microservices Service Oriented Architecture (SOA)</p>
                <div class="details">
                    <span class="status-line">&#10004; Status: UP (200 OK - HEALTHY)</span><br>
                    &#10004; Application: ResolveNow API Gateway<br>
                    &#10004; Architecture: Spring Cloud Netflix Eureka & Gateway<br>
                    &#10004; Security: Stateless Spring Security & JWT Filter<br>
                    &#10004; Active Routes: /auth/**, /complaints/**, /assignments/**, /notifications/**
                </div>
            </div>
        </body>
        </html>
        """;

    @GetMapping("/")
    public ResponseEntity<?> root(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("text/html")) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(HTML_PAGE);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "status", "UP",
                        "statusCode", 200,
                        "message", "ResolveNow API Gateway Server is Running",
                        "services", List.of("auth-service", "complaint-service", "assignment-service", "notification-service")
                ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "statusCode", 200,
                "gateway", "healthy"
        ));
    }
}
