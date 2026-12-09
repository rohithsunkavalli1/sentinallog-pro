package com.sentinellog.controller;

import com.sentinellog.model.ApiLog;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.service.SseNotificationService;
import com.sentinellog.service.ThreatDetectionService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulate")
public class SimulatorController {

    private final ApiLogRepository apiLogRepository;
    private final ThreatDetectionService threatDetectionService;
    private final SseNotificationService sseNotificationService;

    public SimulatorController(ApiLogRepository apiLogRepository,
                               ThreatDetectionService threatDetectionService,
                               SseNotificationService sseNotificationService) {
        this.apiLogRepository = apiLogRepository;
        this.threatDetectionService = threatDetectionService;
        this.sseNotificationService = sseNotificationService;
    }

    @PostMapping("/{type}")
    public ResponseEntity<Map<String, Object>> simulate(@PathVariable String type) {
        int sent = 0;
        int alerts = 0;

        switch (type) {
            case "normal" -> {
                String[] endpoints = {"/api/v1/users/profile", "/api/v1/orders", "/api/v1/catalog/items", "/api/v1/health"};
                for (int i = 0; i < 8; i++) {
                    String ep = endpoints[i % endpoints.length];
                    long latency = ThreadLocalRandom.current().nextLong(18, 95);
                    alerts += ingestAndEvaluate(ep, "GET", "192.168.10." + (20 + i), 200, latency, "ok=true");
                    sent++;
                }
            }
            case "brute-force" -> {
                for (int i = 0; i < 7; i++) {
                    long latency = ThreadLocalRandom.current().nextLong(25, 65);
                    alerts += ingestAndEvaluate("/api/v1/auth/login", "POST", "185.220.101.42", 401, latency,
                            "username=admin attempt=" + (i + 1));
                    sent++;
                }
            }
            case "latency" -> {
                for (int i = 0; i < 3; i++) {
                    long latency = ThreadLocalRandom.current().nextLong(2250, 3100);
                    alerts += ingestAndEvaluate("/api/v1/analytics/export", "GET", "10.0.18.12", 200, latency,
                            "heavy_query=full_table_scan");
                    sent++;
                }
            }
            case "rate-spike" -> {
                for (int i = 0; i < 25; i++) {
                    long latency = ThreadLocalRandom.current().nextLong(8, 25);
                    int status = i > 20 ? 429 : 200;
                    alerts += ingestAndEvaluate("/api/v1/search", "GET", "45.33.32.156", status, latency,
                            "burst_req=" + (i + 1));
                    sent++;
                }
            }
            default -> {
                return ResponseEntity.badRequest().body(Map.of("error", "Unknown simulation type: " + type));
            }
        }

        return ResponseEntity.ok(Map.of(
                "type", type,
                "requestsSent", sent,
                "alertsTriggered", alerts
        ));
    }

    private int ingestAndEvaluate(String endpoint, String method, String ip,
                                  int statusCode, long responseTimeMs, String payloadSummary) {
        ApiLog log = apiLogRepository.save(new ApiLog(
                endpoint, method, ip, statusCode, responseTimeMs, payloadSummary, Instant.now()
        ));
        sseNotificationService.broadcastLog(log);
        List<SecurityAlert> triggered = threatDetectionService.evaluate(log);
        return triggered.size();
    }
}
