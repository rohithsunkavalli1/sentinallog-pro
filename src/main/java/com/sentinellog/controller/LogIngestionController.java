package com.sentinellog.controller;

import com.sentinellog.model.ApiLog;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.repository.ApiKeyRepository;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.service.SseNotificationService;
import com.sentinellog.service.ThreatDetectionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
public class LogIngestionController {

    private final ApiKeyRepository apiKeyRepository;
    private final ApiLogRepository apiLogRepository;
    private final ThreatDetectionService threatDetectionService;
    private final SseNotificationService sseNotificationService;

    public LogIngestionController(ApiKeyRepository apiKeyRepository,
                                  ApiLogRepository apiLogRepository,
                                  ThreatDetectionService threatDetectionService,
                                  SseNotificationService sseNotificationService) {
        this.apiKeyRepository = apiKeyRepository;
        this.apiLogRepository = apiLogRepository;
        this.threatDetectionService = threatDetectionService;
        this.sseNotificationService = sseNotificationService;
    }

    @PostMapping
    public ResponseEntity<?> ingestLog(
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @Valid @RequestBody LogIngestionRequest request) {

        if (apiKey == null || apiKey.isBlank() || apiKeyRepository.findByKeyValueAndActiveTrue(apiKey).isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or missing X-API-KEY"));
        }

        ApiLog log = new ApiLog(
                request.endpoint(),
                request.method().toUpperCase(),
                request.ipAddress(),
                request.statusCode(),
                request.responseTimeMs(),
                request.payloadSummary(),
                Instant.now()
        );

        ApiLog savedLog = apiLogRepository.save(log);
        sseNotificationService.broadcastLog(savedLog);
        List<SecurityAlert> alerts = threatDetectionService.evaluate(savedLog);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", savedLog.getId(),
                "status", "ingested",
                "alertsTriggered", alerts.size()
        ));
    }

    public record LogIngestionRequest(
            @NotBlank String endpoint,
            @NotBlank String method,
            @NotBlank String ipAddress,
            int statusCode,
            long responseTimeMs,
            String payloadSummary
    ) {
    }
}
