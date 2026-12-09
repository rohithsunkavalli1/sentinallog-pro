package com.sentinellog;

import com.sentinellog.model.ApiKey;
import com.sentinellog.model.BlockedIp;
import com.sentinellog.model.DetectionRule;
import com.sentinellog.repository.ApiKeyRepository;
import com.sentinellog.repository.BlockedIpRepository;
import com.sentinellog.repository.DetectionRuleRepository;
import com.sentinellog.service.ThreatDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SentinelLogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private BlockedIpRepository blockedIpRepository;

    @Autowired
    private DetectionRuleRepository detectionRuleRepository;

    @Autowired
    private ThreatDetectionService threatDetectionService;

    private String validApiKey;

    @BeforeEach
    void setUp() {
        ApiKey key = apiKeyRepository.save(new ApiKey("Test Key", "sl_test_key_123456", true));
        validApiKey = key.getKeyValue();
    }

    @Test
    void testIngestionApiKeyValidation() throws Exception {
        String payload = """
            {
                "endpoint": "/api/v1/test",
                "method": "POST",
                "ipAddress": "192.168.1.50",
                "statusCode": 200,
                "responseTimeMs": 45,
                "payloadSummary": "normal payload"
            }
            """;

        // Without API key -> 401 Unauthorized
        mockMvc.perform(post("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());

        // With valid API key -> 201 Created
        mockMvc.perform(post("/api/logs")
                        .header("X-API-KEY", validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ingested"));
    }

    @Test
    void testIpFirewallFilterBlocking() throws Exception {
        String blockedIp = "10.0.0.99";
        blockedIpRepository.save(new BlockedIp(blockedIp, "Suspicious activity", "ADMIN"));

        mockMvc.perform(get("/")
                        .header("X-Forwarded-For", blockedIp))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("IP blocked by SentinelLog Firewall"));
    }

    @Test
    void testThreatDetectionServiceTriggersAlerts() throws Exception {
        // Ensure rule is enabled
        DetectionRule rule = detectionRuleRepository.findByRuleKey("HIGH_LATENCY").orElseGet(() ->
                detectionRuleRepository.save(new DetectionRule("HIGH_LATENCY", "High Latency Spike", 500, 60, true))
        );
        rule.setThresholdValue(100);
        rule.setEnabled(true);
        detectionRuleRepository.save(rule);

        String payload = """
            {
                "endpoint": "/api/v1/heavy",
                "method": "GET",
                "ipAddress": "10.0.0.5",
                "statusCode": 200,
                "responseTimeMs": 350,
                "payloadSummary": "' or 1=1"
            }
            """;

        mockMvc.perform(post("/api/logs")
                        .header("X-API-KEY", validApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertsTriggered").value(2)); // High Latency + SQLi
    }
}
