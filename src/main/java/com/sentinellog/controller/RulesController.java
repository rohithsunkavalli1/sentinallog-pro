package com.sentinellog.controller;

import com.sentinellog.model.ApiKey;
import com.sentinellog.model.DetectionRule;
import com.sentinellog.repository.ApiKeyRepository;
import com.sentinellog.repository.DetectionRuleRepository;
import java.security.SecureRandom;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/rules")
public class RulesController {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final DetectionRuleRepository detectionRuleRepository;
    private final ApiKeyRepository apiKeyRepository;

    public RulesController(DetectionRuleRepository detectionRuleRepository,
                           ApiKeyRepository apiKeyRepository) {
        this.detectionRuleRepository = detectionRuleRepository;
        this.apiKeyRepository = apiKeyRepository;
    }

    @GetMapping
    public String rulesPage(Model model) {
        model.addAttribute("activePage", "rules");
        model.addAttribute("rules", detectionRuleRepository.findAllByOrderByIdAsc());
        model.addAttribute("apiKeys", sortedKeys());
        return "rules";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateRule(@PathVariable Long id,
                             @RequestParam int thresholdValue,
                             @RequestParam int windowSeconds,
                             @RequestParam(defaultValue = "false") boolean enabled,
                             Model model) {
        DetectionRule rule = detectionRuleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + id));
        rule.setThresholdValue(Math.max(1, thresholdValue));
        rule.setWindowSeconds(Math.max(1, windowSeconds));
        rule.setEnabled(enabled);
        DetectionRule saved = detectionRuleRepository.save(rule);

        model.addAttribute("rule", saved);
        return "rules :: ruleCard(saved=true)";
    }

    @PostMapping("/keys/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public String generateApiKey(@RequestParam String label, Model model) {
        String cleanLabel = (label == null || label.isBlank()) ? "Service Ingestion Key" : label.trim();
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        String keyValue = "sl_live_" + HexFormat.of().formatHex(bytes);

        apiKeyRepository.save(new ApiKey(cleanLabel, keyValue, true));
        model.addAttribute("apiKeys", sortedKeys());
        return "rules :: apiKeysList";
    }

    @PostMapping("/keys/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public String revokeApiKey(@PathVariable Long id, Model model) {
        apiKeyRepository.findById(id).ifPresent(key -> {
            key.setActive(false);
            apiKeyRepository.save(key);
        });
        model.addAttribute("apiKeys", sortedKeys());
        return "rules :: apiKeysList";
    }

    private List<ApiKey> sortedKeys() {
        return apiKeyRepository.findAll().stream()
                .sorted(Comparator.comparing(ApiKey::getCreatedAt).reversed())
                .toList();
    }
}
