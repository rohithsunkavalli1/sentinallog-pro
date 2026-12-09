package com.sentinellog.service;

import com.sentinellog.model.ApiLog;
import com.sentinellog.model.DetectionRule;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.repository.DetectionRuleRepository;
import com.sentinellog.repository.SecurityAlertRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ThreatDetectionService {

    private static final List<String> SQLI_SIGNATURES = List.of(
            "' or 1=1", "union select", "drop table", ";--", "' or '1'='1"
    );

    private final DetectionRuleRepository detectionRuleRepository;
    private final ApiLogRepository apiLogRepository;
    private final SecurityAlertRepository securityAlertRepository;
    private final SseNotificationService sseNotificationService;

    public ThreatDetectionService(DetectionRuleRepository detectionRuleRepository,
                                  ApiLogRepository apiLogRepository,
                                  SecurityAlertRepository securityAlertRepository,
                                  SseNotificationService sseNotificationService) {
        this.detectionRuleRepository = detectionRuleRepository;
        this.apiLogRepository = apiLogRepository;
        this.securityAlertRepository = securityAlertRepository;
        this.sseNotificationService = sseNotificationService;
    }

    public List<SecurityAlert> evaluate(ApiLog log) {
        List<SecurityAlert> triggered = new ArrayList<>();
        Instant now = log.getTimestamp() != null ? log.getTimestamp() : Instant.now();

        // 1. Brute Force Rule (dynamic threshold & window)
        detectionRuleRepository.findByRuleKey("BRUTE_FORCE")
                .filter(DetectionRule::isEnabled)
                .ifPresent(rule -> {
                    if (log.getStatusCode() == 401 || log.getStatusCode() == 403) {
                        Instant windowStart = now.minusSeconds(rule.getWindowSeconds());
                        long failures = apiLogRepository.countByIpAddressAndStatusCodeInAndTimestampAfter(
                                log.getIpAddress(), List.of(401, 403), windowStart);
                        if (failures >= rule.getThresholdValue()) {
                            triggered.add(saveAndBroadcast(new SecurityAlert(
                                    "BRUTE_FORCE",
                                    log.getIpAddress(),
                                    "HIGH",
                                    "Brute force detected: " + failures + " failed auth requests in "
                                            + rule.getWindowSeconds() + "s (threshold: " + rule.getThresholdValue() + ")",
                                    false
                            )));
                        }
                    }
                });

        // 2. High Latency Rule (dynamic threshold)
        detectionRuleRepository.findByRuleKey("HIGH_LATENCY")
                .filter(DetectionRule::isEnabled)
                .ifPresent(rule -> {
                    if (log.getResponseTimeMs() > rule.getThresholdValue()) {
                        triggered.add(saveAndBroadcast(new SecurityAlert(
                                "HIGH_LATENCY",
                                log.getIpAddress(),
                                "MEDIUM",
                                "Latency spike " + log.getResponseTimeMs() + "ms exceeded threshold ("
                                        + rule.getThresholdValue() + "ms) on " + log.getEndpoint(),
                                false
                        )));
                    }
                });

        // 3. Rate Spike Rule (dynamic threshold & window)
        detectionRuleRepository.findByRuleKey("RATE_SPIKE")
                .filter(DetectionRule::isEnabled)
                .ifPresent(rule -> {
                    Instant windowStart = now.minusSeconds(rule.getWindowSeconds());
                    long recentCount = apiLogRepository.countByIpAddressAndTimestampAfter(
                            log.getIpAddress(), windowStart);
                    if (recentCount > rule.getThresholdValue()) {
                        triggered.add(saveAndBroadcast(new SecurityAlert(
                                "RATE_SPIKE",
                                log.getIpAddress(),
                                "HIGH",
                                "Rate spike detected: " + recentCount + " requests in "
                                        + rule.getWindowSeconds() + "s (threshold: " + rule.getThresholdValue() + ")",
                                false
                        )));
                    }
                });

        // 4. SQLi / Malicious Payload Signature
        if (log.getPayloadSummary() != null) {
            String lower = log.getPayloadSummary().toLowerCase(Locale.ROOT);
            boolean sqliDetected = SQLI_SIGNATURES.stream().anyMatch(lower::contains);
            if (sqliDetected) {
                triggered.add(saveAndBroadcast(new SecurityAlert(
                        "SQLI_ATTEMPT",
                        log.getIpAddress(),
                        "CRITICAL",
                        "Malicious SQLi payload detected on " + log.getEndpoint() + ": " + log.getPayloadSummary(),
                        false
                )));
            }
        }

        return triggered;
    }

    private SecurityAlert saveAndBroadcast(SecurityAlert alert) {
        SecurityAlert saved = securityAlertRepository.save(alert);
        sseNotificationService.broadcastAlert(saved);
        return saved;
    }
}
