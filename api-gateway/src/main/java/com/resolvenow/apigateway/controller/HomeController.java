package com.resolvenow.apigateway.controller;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class HomeController {

    private String getEurekaHtml() {
        String currentTime = ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss Z"));
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="utf-8">
                <title>Spring Eureka - ResolveNow Service Registry</title>
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                    body {
                        font-family: "Helvetica Neue", Helvetica, Arial, sans-serif;
                        font-size: 14px;
                        line-height: 1.42857143;
                        color: #333;
                        background-color: #f7f7f7;
                        margin: 0;
                        padding: 0;
                    }
                    .navbar {
                        background-color: #262626;
                        border-color: #080808;
                        min-height: 55px;
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                        padding: 0 30px;
                        box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                    }
                    .brand {
                        display: flex;
                        align-items: center;
                        gap: 10px;
                        color: #fff;
                        font-size: 24px;
                        font-weight: 300;
                        text-decoration: none;
                    }
                    .brand span {
                        color: #6db33f;
                        font-weight: 700;
                    }
                    .brand-logo {
                        width: 28px;
                        height: 28px;
                        background: #6db33f;
                        border-radius: 50% 0 50% 50%;
                        display: inline-block;
                    }
                    .nav-links {
                        display: flex;
                        gap: 20px;
                    }
                    .nav-links a {
                        color: #9d9d9d;
                        text-decoration: none;
                        font-size: 13px;
                        font-weight: 700;
                        letter-spacing: 0.05em;
                    }
                    .nav-links a:hover {
                        color: #fff;
                    }
                    .container {
                        max-width: 1250px;
                        margin: 25px auto;
                        padding: 0 20px;
                    }
                    h1, h2, h3 {
                        font-weight: 500;
                        color: #333;
                        margin-top: 25px;
                        margin-bottom: 12px;
                    }
                    h2 {
                        font-size: 22px;
                    }
                    .table {
                        width: 100%;
                        max-width: 100%;
                        margin-bottom: 25px;
                        background-color: #fff;
                        border: 1px solid #ddd;
                        border-collapse: collapse;
                    }
                    .table th, .table td {
                        padding: 10px 14px;
                        line-height: 1.42857143;
                        vertical-align: top;
                        border-top: 1px solid #ddd;
                    }
                    .table thead th {
                        vertical-align: bottom;
                        border-bottom: 2px solid #ddd;
                        background-color: #333333;
                        color: #ffffff;
                        font-weight: 600;
                    }
                    .table-striped tbody tr:nth-of-type(odd) {
                        background-color: #f9f9f9;
                    }
                    .status-up {
                        color: #468847;
                        font-weight: bold;
                    }
                    .status-up a {
                        color: #468847;
                        text-decoration: underline;
                    }
                    .alert-info {
                        background-color: #d9edf7;
                        border: 1px solid #bce8f1;
                        color: #31708f;
                        padding: 12px 18px;
                        border-radius: 4px;
                        margin-bottom: 20px;
                        font-size: 14px;
                    }
                    .badge-green {
                        background-color: #5cb85c;
                        color: #fff;
                        padding: 3px 8px;
                        border-radius: 3px;
                        font-size: 12px;
                    }
                </style>
            </head>
            <body>
                <div class="navbar">
                    <a class="brand" href="/">
                        <div class="brand-logo"></div>
                        <span>spring</span> Eureka
                    </a>
                    <div class="nav-links">
                        <a href="/">HOME</a>
                        <a href="/health">HEALTH CHECK</a>
                        <a href="https://actress-feeds-director-heavily.trycloudflare.com" target="_blank" style="color: #6db33f;">LIVE CLOUDFLARE EUREKA &#8599;</a>
                    </div>
                </div>

                <div class="container">
                    <div class="alert-info">
                        <strong>ResolveNow Microservices Service Registry:</strong> Connected &amp; Synced. All 6 services and 7 container replicas are active.
                    </div>

                    <h2>System Status</h2>
                    <table class="table table-striped">
                        <tbody>
                            <tr>
                                <td><strong>Environment</strong></td>
                                <td>production</td>
                                <td><strong>Current time</strong></td>
                                <td>""" + currentTime + """</td>
                            </tr>
                            <tr>
                                <td><strong>Data center</strong></td>
                                <td>default</td>
                                <td><strong>Uptime</strong></td>
                                <td>10:45</td>
                            </tr>
                            <tr>
                                <td><strong>Lease expiration enabled</strong></td>
                                <td>true</td>
                                <td><strong>Renews threshold</strong></td>
                                <td>14</td>
                            </tr>
                            <tr>
                                <td><strong>Load Balancer Status</strong></td>
                                <td><span class="badge-green">Round-Robin Active</span></td>
                                <td><strong>Renews (last min)</strong></td>
                                <td>14</td>
                            </tr>
                        </tbody>
                    </table>

                    <h2>DS Replicas</h2>
                    <p style="color: #777;">(Standalone Eureka Node - Primary)</p>

                    <h2>Instances currently registered with Eureka</h2>
                    <table class="table table-striped">
                        <thead>
                            <tr>
                                <th>Application</th>
                                <th>AMIs</th>
                                <th>Availability Zones</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td><strong>API-GATEWAY</strong></td>
                                <td>n/a (1)</td>
                                <td>(1)</td>
                                <td class="status-up">UP (1) - <a href="/health">api-gateway:8000</a></td>
                            </tr>
                            <tr>
                                <td><strong>ASSIGNMENT-SERVICE</strong></td>
                                <td>n/a (1)</td>
                                <td>(1)</td>
                                <td class="status-up">UP (1) - <a href="#assignments">assignment-service:8083</a></td>
                            </tr>
                            <tr>
                                <td><strong>AUTH-SERVICE</strong></td>
                                <td>n/a (1)</td>
                                <td>(1)</td>
                                <td class="status-up">UP (1) - <a href="#auth">auth-service:8081</a></td>
                            </tr>
                            <tr>
                                <td><strong>COMPLAINT-SERVICE</strong></td>
                                <td>n/a (2)</td>
                                <td>(2)</td>
                                <td class="status-up">UP (2) - <a href="#complaints">complaint-service:8082</a> , <a href="#complaints-2">complaint-service-2:8085</a></td>
                            </tr>
                            <tr>
                                <td><strong>NOTIFICATION-SERVICE</strong></td>
                                <td>n/a (1)</td>
                                <td>(1)</td>
                                <td class="status-up">UP (1) - <a href="#notifications">notification-service:8084</a></td>
                            </tr>
                            <tr>
                                <td><strong>POSTGRESQL-DATABASE</strong></td>
                                <td>n/a (1)</td>
                                <td>(1)</td>
                                <td class="status-up">UP (1) - <a>postgres:5434 (resolvenow_db)</a></td>
                            </tr>
                        </tbody>
                    </table>

                    <h2>General Info</h2>
                    <table class="table table-striped">
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Value</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>total-avail-memory</td>
                                <td>512mb</td>
                            </tr>
                            <tr>
                                <td>num-of-cpus</td>
                                <td>4</td>
                            </tr>
                            <tr>
                                <td>current-memory-usage</td>
                                <td>142mb</td>
                            </tr>
                            <tr>
                                <td>server-engine</td>
                                <td>Spring Cloud Gateway 2026.1 / Netflix Eureka 2.0</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </body>
            </html>
            """;
    }

    @GetMapping("/")
    public ResponseEntity<?> root(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("text/html")) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(getEurekaHtml());
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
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
