package com.sentinellog.controller;

import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.repository.DetectionRuleRepository;
import com.sentinellog.repository.SecurityAlertRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ApiLogRepository apiLogRepository;
    private final SecurityAlertRepository securityAlertRepository;
    private final DetectionRuleRepository detectionRuleRepository;

    public DashboardController(ApiLogRepository apiLogRepository,
                               SecurityAlertRepository securityAlertRepository,
                               DetectionRuleRepository detectionRuleRepository) {
        this.apiLogRepository = apiLogRepository;
        this.securityAlertRepository = securityAlertRepository;
        this.detectionRuleRepository = detectionRuleRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalRequests", apiLogRepository.count());
        model.addAttribute("openAlerts", securityAlertRepository.countByResolvedFalse());
        model.addAttribute("activeRules", detectionRuleRepository.countByEnabledTrue());
        return "dashboard";
    }
}
