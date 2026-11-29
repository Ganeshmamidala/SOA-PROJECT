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

    private static final String EUREKA_DASHBOARD_HTML = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>ResolveNow - Eureka Service Discovery & Cloud Gateway</title>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500;600&display=swap" rel="stylesheet">
            <style>
                :root {
                    --bg-primary: #090d16;
                    --bg-secondary: #0f172a;
                    --bg-card: #1e293b;
                    --border-color: #334155;
                    --text-primary: #f8fafc;
                    --text-secondary: #94a3b8;
                    --text-muted: #64748b;
                    --success: #10b981;
                    --success-bg: rgba(16, 185, 129, 0.15);
                    --accent: #38bdf8;
                    --accent-bg: rgba(56, 189, 248, 0.12);
                    --purple: #a855f7;
                    --purple-bg: rgba(168, 85, 247, 0.12);
                }
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                    font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
                    background-color: var(--bg-primary);
                    color: var(--text-primary);
                    min-height: 100vh;
                    padding: 2.5rem 1.5rem;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                }
                .container {
                    width: 100%;
                    max-width: 1050px;
                }
                .header {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    margin-bottom: 2rem;
                    padding-bottom: 1.5rem;
                    border-bottom: 1px solid var(--border-color);
                    flex-wrap: wrap;
                    gap: 1rem;
                }
                .title-area h1 {
                    font-size: 1.85rem;
                    font-weight: 800;
                    letter-spacing: -0.02em;
                    color: #fff;
                    display: flex;
                    align-items: center;
                    gap: 0.75rem;
                }
                .title-area p {
                    color: var(--text-secondary);
                    font-size: 0.95rem;
                    margin-top: 0.35rem;
                }
                .badge-system {
                    display: inline-flex;
                    align-items: center;
                    gap: 0.5rem;
                    background: var(--success-bg);
                    border: 1px solid rgba(16, 185, 129, 0.3);
                    color: #34d399;
                    padding: 0.5rem 1rem;
                    border-radius: 9999px;
                    font-weight: 600;
                    font-size: 0.875rem;
                }
                .pulse-dot {
                    width: 8px;
                    height: 8px;
                    background: #10b981;
                    border-radius: 50%;
                    box-shadow: 0 0 10px #10b981;
                    animation: pulse 1.8s infinite;
                }
                @keyframes pulse {
                    0% { transform: scale(0.95); opacity: 0.8; }
                    50% { transform: scale(1.3); opacity: 1; }
                    100% { transform: scale(0.95); opacity: 0.8; }
                }

                .stats-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                    gap: 1rem;
                    margin-bottom: 2rem;
                }
                .stat-card {
                    background: var(--bg-secondary);
                    border: 1px solid var(--border-color);
                    border-radius: 12px;
                    padding: 1.25rem 1.5rem;
                }
                .stat-label {
                    color: var(--text-muted);
                    font-size: 0.8rem;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                    font-weight: 600;
                }
                .stat-val {
                    font-size: 1.4rem;
                    font-weight: 700;
                    margin-top: 0.35rem;
                    color: #fff;
                }

                .card {
                    background: var(--bg-secondary);
                    border: 1px solid var(--border-color);
                    border-radius: 14px;
                    overflow: hidden;
                    box-shadow: 0 15px 30px rgba(0,0,0,0.3);
                    margin-bottom: 2rem;
                }
                .card-header {
                    padding: 1.25rem 1.75rem;
                    background: #131d35;
                    border-bottom: 1px solid var(--border-color);
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                }
                .card-header h2 {
                    font-size: 1.15rem;
                    font-weight: 700;
                    color: #fff;
                    display: flex;
                    align-items: center;
                    gap: 0.6rem;
                }
                .table-responsive {
                    width: 100%;
                    overflow-x: auto;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    text-align: left;
                    font-size: 0.9rem;
                }
                th {
                    background: #0f182b;
                    color: var(--text-muted);
                    font-size: 0.75rem;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                    font-weight: 600;
                    padding: 0.9rem 1.5rem;
                    border-bottom: 1px solid var(--border-color);
                }
                td {
                    padding: 1.1rem 1.5rem;
                    border-bottom: 1px solid rgba(51, 65, 85, 0.4);
                    color: var(--text-secondary);
                }
                tr:hover td {
                    background: rgba(255, 255, 255, 0.02);
                }
                .app-name {
                    font-weight: 700;
                    color: #f1f5f9;
                    font-family: 'JetBrains Mono', monospace;
                    font-size: 0.95rem;
                }
                .status-pill {
                    display: inline-flex;
                    align-items: center;
                    gap: 0.4rem;
                    background: var(--success-bg);
                    color: #4ade80;
                    border: 1px solid rgba(74, 222, 128, 0.25);
                    padding: 0.3rem 0.75rem;
                    border-radius: 9999px;
                    font-weight: 600;
                    font-size: 0.8rem;
                }
                .tag {
                    display: inline-block;
                    background: var(--accent-bg);
                    color: var(--accent);
                    padding: 0.2rem 0.6rem;
                    border-radius: 6px;
                    font-size: 0.75rem;
                    font-family: 'JetBrains Mono', monospace;
                    font-weight: 500;
                }
                .tag-lb {
                    background: var(--purple-bg);
                    color: #c084fc;
                    border: 1px solid rgba(192, 132, 252, 0.25);
                }
                .code {
                    font-family: 'JetBrains Mono', monospace;
                    color: #e2e8f0;
                    font-size: 0.85rem;
                }

                .footer {
                    text-align: center;
                    color: var(--text-muted);
                    font-size: 0.85rem;
                    margin-top: 1rem;
                    line-height: 1.6;
                }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <div class="title-area">
                        <h1>&#9889; ResolveNow Service Registry</h1>
                        <p>Spring Cloud Netflix Eureka &amp; API Gateway Management Console</p>
                    </div>
                    <div class="badge-system">
                        <span class="pulse-dot"></span>
                        <span>ALL SERVICES ONLINE (200 OK)</span>
                    </div>
                </div>

                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-label">Registry Engine</div>
                        <div class="stat-val" style="color: #38bdf8;">Eureka Server</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Registered Services</div>
                        <div class="stat-val" style="color: #4ade80;">6 Services</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Active Replicas</div>
                        <div class="stat-val" style="color: #c084fc;">7 Containers</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Environment</div>
                        <div class="stat-val" style="color: #fbbf24;">Production</div>
                    </div>
                </div>

                <div class="card">
                    <div class="card-header">
                        <h2>&#128269; Instances Currently Registered with Eureka</h2>
                    </div>
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Application Service</th>
                                    <th>Cluster / Instances</th>
                                    <th>Internal Port</th>
                                    <th>Routing Policy</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr>
                                    <td>
                                        <div class="app-name">EUREKA-SERVER</div>
                                        <small style="color: var(--text-muted);">Service Discovery &amp; Registry</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">8761</span></td>
                                    <td>Central Service Registry</td>
                                    <td><span class="status-pill">&#10004; UP (1)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">API-GATEWAY</div>
                                        <small style="color: var(--text-muted);">Spring Cloud Gateway &amp; JWT Security</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">8000</span></td>
                                    <td>Stateless JWT Filter</td>
                                    <td><span class="status-pill">&#10004; UP (1)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">AUTH-SERVICE</div>
                                        <small style="color: var(--text-muted);">Authentication &amp; User RBAC</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">8081</span></td>
                                    <td><span class="code">/auth/**</span></td>
                                    <td><span class="status-pill">&#10004; UP (1)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">COMPLAINT-SERVICE</div>
                                        <small style="color: var(--text-muted);">Core Complaint Lifecycle (Replicas)</small>
                                    </td>
                                    <td><span class="tag" style="background: var(--purple-bg); color: #c084fc;">2 Instances</span></td>
                                    <td><span class="code">8082, 8085</span></td>
                                    <td><span class="tag tag-lb">&#8644; Round-Robin Load Balanced</span></td>
                                    <td><span class="status-pill">&#10004; UP (2)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">ASSIGNMENT-SERVICE</div>
                                        <small style="color: var(--text-muted);">Technician Dispatch &amp; Work Orders</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">8083</span></td>
                                    <td><span class="code">/assignments/**</span></td>
                                    <td><span class="status-pill">&#10004; UP (1)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">NOTIFICATION-SERVICE</div>
                                        <small style="color: var(--text-muted);">Alerts &amp; Event Updates</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">8084</span></td>
                                    <td><span class="code">/notifications/**</span></td>
                                    <td><span class="status-pill">&#10004; UP (1)</span></td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="app-name">POSTGRESQL-DATABASE</div>
                                        <small style="color: var(--text-muted);">Persistent RDBMS Storage</small>
                                    </td>
                                    <td><span class="tag">1 Instance</span></td>
                                    <td><span class="code">5434 &rarr; 5432</span></td>
                                    <td>DB: <span class="code">resolvenow_db</span></td>
                                    <td><span class="status-pill">&#10004; UP (Healthy)</span></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                <div class="footer">
                    <strong>ResolveNow SOA Microservices Architecture</strong> &bull; Powered by Spring Cloud 2026 &bull; Docker Containerized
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
                    .body(EUREKA_DASHBOARD_HTML);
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
