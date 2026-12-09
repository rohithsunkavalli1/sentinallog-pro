package com.sentinellog.config;

import com.sentinellog.model.ApiKey;
import com.sentinellog.model.ApiLog;
import com.sentinellog.model.DetectionRule;
import com.sentinellog.model.Role;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.model.User;
import com.sentinellog.repository.ApiKeyRepository;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.repository.DetectionRuleRepository;
import com.sentinellog.repository.SecurityAlertRepository;
import com.sentinellog.repository.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final DetectionRuleRepository detectionRuleRepository;
    private final ApiLogRepository apiLogRepository;
    private final SecurityAlertRepository securityAlertRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      ApiKeyRepository apiKeyRepository,
                      DetectionRuleRepository detectionRuleRepository,
                      ApiLogRepository apiLogRepository,
                      SecurityAlertRepository securityAlertRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.detectionRuleRepository = detectionRuleRepository;
        this.apiLogRepository = apiLogRepository;
        this.securityAlertRepository = securityAlertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedApiKeys();
        seedDetectionRules();
        seedApiLogs();
        seedSecurityAlerts();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User("admin", passwordEncoder.encode("admin123"), Role.ADMIN),
                    new User("analyst", passwordEncoder.encode("analyst123"), Role.ANALYST)
            ));
        }
    }

    private void seedApiKeys() {
        if (apiKeyRepository.count() == 0) {
            apiKeyRepository.save(new ApiKey(
                    "Default Production Ingestion Key",
                    "sl_live_demo_key_987654321",
                    true
            ));
        }
    }

    private void seedDetectionRules() {
        if (detectionRuleRepository.count() == 0) {
            detectionRuleRepository.saveAll(List.of(
                    new DetectionRule("BRUTE_FORCE", "Brute-Force Login Shield", 5, 60, true),
                    new DetectionRule("HIGH_LATENCY", "High Latency Anomaly", 1500, 60, true),
                    new DetectionRule("RATE_SPIKE", "Rate Spike Detection", 20, 10, true)
            ));
        } else {
            detectionRuleRepository.findByRuleKey("BRUTE_FORCE").ifPresent(r -> {
                r.setName("Brute-Force Login Shield");
                detectionRuleRepository.save(r);
            });
            detectionRuleRepository.findByRuleKey("HIGH_LATENCY").ifPresent(r -> {
                r.setName("High Latency Anomaly");
                detectionRuleRepository.save(r);
            });
            detectionRuleRepository.findByRuleKey("RATE_SPIKE").ifPresent(r -> {
                r.setName("Rate Spike Detection");
                detectionRuleRepository.save(r);
            });
        }
    }

    private void seedApiLogs() {
        if (apiLogRepository.count() == 0) {
            Instant now = Instant.now();
            List<ApiLog> logs = List.of(
                    new ApiLog("/api/v1/users/profile", "GET", "192.168.10.24", 200, 42, "userId=usr_8821", now.minus(14, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/orders", "POST", "172.16.4.18", 201, 118, "orderTotal=249.00", now.minus(13, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/auth/login", "POST", "185.220.101.45", 401, 64, "username=admin_root (invalid)", now.minus(12, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/auth/login", "POST", "185.220.101.45", 401, 59, "username=admin (invalid)", now.minus(11, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/catalog/items", "GET", "10.0.14.92", 200, 31, "category=cloud-waf", now.minus(10, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/payments/charge", "POST", "203.0.113.77", 200, 215, "currency=USD amount=99.00", now.minus(9, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/search", "GET", "45.155.205.91", 403, 18, "q=' OR 1=1 --", now.minus(8, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/analytics/export", "GET", "10.0.18.12", 200, 1840, "format=csv rows=25000", now.minus(7, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/webhooks/stripe", "POST", "54.187.205.235", 200, 88, "event=invoice.paid", now.minus(6, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/auth/token", "POST", "198.51.100.34", 429, 12, "rate_limit_exceeded", now.minus(5, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/users/settings", "PATCH", "192.168.10.24", 200, 54, "mfaEnabled=true", now.minus(4, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/admin/audit", "GET", "91.240.118.172", 403, 22, "missing_admin_scope", now.minus(3, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/orders/ord_9912", "GET", "172.16.4.18", 200, 47, "status=shipped", now.minus(2, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/billing/invoices", "GET", "10.0.14.92", 500, 2310, "upstream_timeout=db_replica", now.minus(1, ChronoUnit.MINUTES)),
                    new ApiLog("/api/v1/health", "GET", "127.0.0.1", 200, 6, "status=UP", now.minus(20, ChronoUnit.SECONDS))
            );
            apiLogRepository.saveAll(logs);
        }
    }

    private void seedSecurityAlerts() {
        if (securityAlertRepository.count() == 0) {
            securityAlertRepository.saveAll(List.of(
                    new SecurityAlert(
                            "BRUTE_FORCE",
                            "185.220.101.45",
                            "HIGH",
                            "Multiple failed authentication attempts (401) detected on /api/v1/auth/login",
                            false
                    ),
                    new SecurityAlert(
                            "HIGH_LATENCY",
                            "10.0.18.12",
                            "MEDIUM",
                            "Response time 1840ms exceeded threshold (1500ms) on /api/v1/analytics/export",
                            false
                    )
            ));
        }
    }
}
