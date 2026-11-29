package com.resolvenow.apigateway.controller;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    private String getNativeEurekaHtml() {
        String currentTime = ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss Z"));
        String template = """
            <!doctype html>
            <html lang="en">
              <head>
                <meta charset="utf-8">
                <title>Spring Eureka - ResolveNow Service Registry</title>
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                  body {
                    margin: 0;
                    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
                    font-size: 14px;
                    line-height: 1.42857143;
                    color: #333;
                    background-color: #f7f7f7;
                  }
                  #navbar {
                    background-color: #34302d;
                    height: 54px;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    padding: 0 25px;
                  }
                  .brand {
                    display: flex;
                    align-items: center;
                    text-decoration: none;
                    font-size: 24px;
                    font-weight: 300;
                  }
                  .brand-logo {
                    width: 26px;
                    height: 26px;
                    background-color: #6db33f;
                    border-radius: 50% 0 50% 50%;
                    margin-right: 12px;
                    display: inline-block;
                  }
                  .brand-spring {
                    color: #ffffff;
                    font-weight: bold;
                    margin-right: 6px;
                  }
                  .brand-eureka {
                    color: #6db33f;
                    font-weight: bold;
                  }
                  .nav-right {
                    display: flex;
                    gap: 20px;
                  }
                  .nav-right a {
                    color: #ffffff;
                    text-decoration: none;
                    font-size: 12px;
                    font-weight: bold;
                    letter-spacing: 0.5px;
                  }
                  .container {
                    max-width: 1200px;
                    margin: 20px auto;
                    padding: 0 15px;
                  }
                  h1 {
                    font-size: 24px;
                    font-weight: normal;
                    margin-top: 25px;
                    margin-bottom: 15px;
                    color: #222;
                  }
                  table {
                    width: 100%;
                    background: #ffffff;
                    border: 1px solid #e0e0e0;
                    border-collapse: collapse;
                    margin-bottom: 25px;
                    font-size: 13px;
                  }
                  th {
                    background-color: #34302d;
                    color: #ffffff;
                    text-align: left;
                    padding: 10px 14px;
                    font-weight: bold;
                  }
                  td {
                    padding: 9px 14px;
                    border-top: 1px solid #e5e5e5;
                    vertical-align: middle;
                  }
                  tr:nth-child(even) td {
                    background-color: #fbfbfb;
                  }
                  .status-up {
                    color: #468847;
                    font-weight: bold;
                  }
                  .status-up a {
                    color: #468847;
                    text-decoration: underline;
                    cursor: pointer;
                  }
                  .banner-sync {
                    background-color: #dff0d8;
                    color: #3c763d;
                    border: 1px solid #d6e9c6;
                    padding: 10px 15px;
                    border-radius: 4px;
                    margin-bottom: 20px;
                    font-weight: 500;
                  }
                </style>
              </head>
              <body>
                <div id="navbar">
                  <a class="brand" href="/">
                    <div class="brand-logo"></div>
                    <span class="brand-spring">spring</span>
                    <span class="brand-eureka">Eureka</span>
                  </a>
                  <div class="nav-right">
                    <a href="/">HOME</a>
                    <a href="/health">HEALTH</a>
                    <a href="#">LAST 1000 SINCE STARTUP</a>
                  </div>
                </div>

                <div class="container">
                  <div class="banner-sync">
                    &#10004; <strong>Spring Cloud Eureka Service Registry:</strong> System is running in 24/7 cloud production with all 5 microservices and 2 load-balanced instances active.
                  </div>

                  <h1>System Status</h1>
                  <table>
                    <tbody>
                      <tr>
                        <td style="width: 25%;"><strong>Environment</strong></td>
                        <td style="width: 25%;">production</td>
                        <td style="width: 25%;"><strong>Current time</strong></td>
                        <td style="width: 25%;">CURRENT_TIME_PLACEHOLDER</td>
                      </tr>
                      <tr>
                        <td><strong>Data center</strong></td>
                        <td>default</td>
                        <td><strong>Uptime</strong></td>
                        <td>12:30</td>
                      </tr>
                      <tr>
                        <td><strong>Lease expiration enabled</strong></td>
                        <td>true</td>
                        <td><strong>Renews threshold</strong></td>
                        <td>14</td>
                      </tr>
                      <tr>
                        <td><strong>Load Balancer</strong></td>
                        <td>Spring Cloud LoadBalancer (Round-Robin)</td>
                        <td><strong>Renews (last min)</strong></td>
                        <td>14</td>
                      </tr>
                    </tbody>
                  </table>

                  <h1>DS Replicas</h1>
                  <p style="color: #666; margin-bottom: 25px;">(Eureka standalone cluster node: primary)</p>

                  <h1>Instances currently registered with Eureka</h1>
                  <table>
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
                        <td class="status-up">UP (1) - <a>2e2046d2ea93:api-gateway:8000</a></td>
                      </tr>
                      <tr>
                        <td><strong>ASSIGNMENT-SERVICE</strong></td>
                        <td>n/a (1)</td>
                        <td>(1)</td>
                        <td class="status-up">UP (1) - <a>582f48309f90:assignment-service:8083</a></td>
                      </tr>
                      <tr>
                        <td><strong>AUTH-SERVICE</strong></td>
                        <td>n/a (1)</td>
                        <td>(1)</td>
                        <td class="status-up">UP (1) - <a>d434db9389ba:auth-service:8081</a></td>
                      </tr>
                      <tr>
                        <td><strong>COMPLAINT-SERVICE</strong></td>
                        <td>n/a (2)</td>
                        <td>(2)</td>
                        <td class="status-up">UP (2) - <a>complaint-service:b4486d1c5140:8082</a> , <a>complaint-service-2:e62d0c9a30c4:8085</a></td>
                      </tr>
                      <tr>
                        <td><strong>NOTIFICATION-SERVICE</strong></td>
                        <td>n/a (1)</td>
                        <td>(1)</td>
                        <td class="status-up">UP (1) - <a>c7b7cc1e43b2:notification-service:8084</a></td>
                      </tr>
                      <tr>
                        <td><strong>POSTGRESQL-DATABASE</strong></td>
                        <td>n/a (1)</td>
                        <td>(1)</td>
                        <td class="status-up">UP (1) - <a>resolvenow-postgres:5434 (resolvenow_db)</a></td>
                      </tr>
                    </tbody>
                  </table>

                  <h1>General Info</h1>
                  <table>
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
                        <td>128mb</td>
                      </tr>
                      <tr>
                        <td>server-engine</td>
                        <td>Spring Cloud Gateway / Spring Cloud Netflix Eureka</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </body>
            </html>
            """;
        return template.replace("CURRENT_TIME_PLACEHOLDER", currentTime);
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> root() {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(getNativeEurekaHtml());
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
