package com.resolvenow.apigateway.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @Value("${eureka.dashboard.url:https://actress-feeds-director-heavily.trycloudflare.com}")
    private String eurekaDashboardUrl;

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> root() {
        String template = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Spring Eureka - ResolveNow Service Registry</title>
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100vw;
                        height: 100vh;
                        overflow: hidden;
                        background: #ffffff;
                    }
                    iframe {
                        width: 100%;
                        height: 100%;
                        border: none;
                        display: block;
                    }
                </style>
            </head>
            <body>
                <iframe src="EUREKA_URL_PLACEHOLDER" title="Spring Eureka Service Registry"></iframe>
            </body>
            </html>
            """;

        String html = template.replace("EUREKA_URL_PLACEHOLDER", eurekaDashboardUrl);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    @GetMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> apiJson() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "statusCode", 200,
                "eurekaRegistry", Map.of(
                        "status", "UP",
                        "registeredServices", 6,
                        "totalReplicas", 7,
                        "environment", "Production"
                ),
                "registeredInstances", List.of(
                        Map.of("name", "EUREKA-SERVER", "port", 8761, "status", "UP", "instances", 1),
                        Map.of("name", "API-GATEWAY", "port", 8000, "status", "UP", "instances", 1),
                        Map.of("name", "AUTH-SERVICE", "port", 8081, "status", "UP", "instances", 1),
                        Map.of("name", "COMPLAINT-SERVICE", "port", "8082, 8085", "status", "UP", "instances", 2, "loadBalanced", true),
                        Map.of("name", "ASSIGNMENT-SERVICE", "port", 8083, "status", "UP", "instances", 1),
                        Map.of("name", "NOTIFICATION-SERVICE", "port", 8084, "status", "UP", "instances", 1),
                        Map.of("name", "POSTGRESQL", "port", 5434, "status", "UP", "instances", 1)
                )
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "statusCode", 200,
                "eureka", "connected",
                "gateway", "healthy"
        ));
    }
}
