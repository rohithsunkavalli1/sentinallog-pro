package com.sentinellog.controller;

import com.sentinellog.model.ApiLog;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.repository.BlockedIpRepository;
import com.sentinellog.repository.SecurityAlertRepository;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private static final DateTimeFormatter BUCKET_FMT =
            DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

    private final ApiLogRepository apiLogRepository;
    private final SecurityAlertRepository securityAlertRepository;
    private final BlockedIpRepository blockedIpRepository;

    public DashboardController(ApiLogRepository apiLogRepository,
                               SecurityAlertRepository securityAlertRepository,
                               BlockedIpRepository blockedIpRepository) {
        this.apiLogRepository = apiLogRepository;
        this.securityAlertRepository = securityAlertRepository;
        this.blockedIpRepository = blockedIpRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<ApiLog> allLogs = apiLogRepository.findAll();
        long totalRequests = allLogs.size();
        long avgLatencyMs = allLogs.isEmpty() ? 0
                : Math.round(allLogs.stream().mapToLong(ApiLog::getResponseTimeMs).average().orElse(0));

        List<ApiLog> recentLogs = apiLogRepository.findTop50ByOrderByTimestampDesc()
                .stream().limit(20).toList();
        List<SecurityAlert> recentAlerts = securityAlertRepository.findTop20ByOrderByCreatedAtDesc()
                .stream().filter(a -> !a.isResolved()).limit(10).toList();

        // Build Chart.js buckets (last 8 time buckets)
        Map<String, int[]> buckets = new LinkedHashMap<>();
        List<ApiLog> chronological = new ArrayList<>(allLogs);
        Collections.reverse(chronological);
        for (ApiLog log : allLogs) {
            String label = BUCKET_FMT.format(log.getTimestamp());
            int[] counts = buckets.computeIfAbsent(label, k -> new int[2]); // [normal, threat]
            if (log.getStatusCode() >= 400 || log.getResponseTimeMs() > 1500) {
                counts[1]++;
            } else {
                counts[0]++;
            }
        }

        List<String> chartLabels = new ArrayList<>(buckets.keySet());
        if (chartLabels.size() > 8) {
            chartLabels = chartLabels.subList(chartLabels.size() - 8, chartLabels.size());
        }
        List<Integer> normalCounts = new ArrayList<>();
        List<Integer> threatCounts = new ArrayList<>();
        for (String lbl : chartLabels) {
            normalCounts.add(buckets.get(lbl)[0]);
            threatCounts.add(buckets.get(lbl)[1]);
        }

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalRequests", totalRequests);
        model.addAttribute("openAlerts", securityAlertRepository.countByResolvedFalse());
        model.addAttribute("blockedCount", blockedIpRepository.count());
        model.addAttribute("avgLatencyMs", avgLatencyMs);
        model.addAttribute("recentLogs", recentLogs);
        model.addAttribute("recentAlerts", recentAlerts);
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("normalCounts", normalCounts);
        model.addAttribute("threatCounts", threatCounts);
        return "dashboard";
    }

    @PostMapping("/dashboard/alerts/{id}/resolve")
    @ResponseBody
    public String resolveAlert(@PathVariable Long id) {
        securityAlertRepository.findById(id).ifPresent(alert -> {
            alert.setResolved(true);
            securityAlertRepository.save(alert);
        });
        return "";
    }

    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Map<String, Object> getDashboardStats() {
        List<ApiLog> allLogs = apiLogRepository.findAll();
        long totalRequests = allLogs.size();
        long avgLatencyMs = allLogs.isEmpty() ? 0
                : Math.round(allLogs.stream().mapToLong(ApiLog::getResponseTimeMs).average().orElse(0));

        List<ApiLog> recentLogs = apiLogRepository.findTop50ByOrderByTimestampDesc()
                .stream().limit(20).toList();
        List<SecurityAlert> recentAlerts = securityAlertRepository.findTop20ByOrderByCreatedAtDesc()
                .stream().filter(a -> !a.isResolved()).limit(10).toList();

        Map<String, int[]> buckets = new LinkedHashMap<>();
        for (ApiLog log : allLogs) {
            String label = BUCKET_FMT.format(log.getTimestamp());
            int[] counts = buckets.computeIfAbsent(label, k -> new int[2]);
            if (log.getStatusCode() >= 400 || log.getResponseTimeMs() > 1500) {
                counts[1]++;
            } else {
                counts[0]++;
            }
        }

        List<String> chartLabels = new ArrayList<>(buckets.keySet());
        if (chartLabels.size() > 8) {
            chartLabels = chartLabels.subList(chartLabels.size() - 8, chartLabels.size());
        }
        List<Integer> normalCounts = new ArrayList<>();
        List<Integer> threatCounts = new ArrayList<>();
        for (String lbl : chartLabels) {
            normalCounts.add(buckets.get(lbl)[0]);
            threatCounts.add(buckets.get(lbl)[1]);
        }

        return Map.of(
                "totalRequests", totalRequests,
                "openAlerts", securityAlertRepository.countByResolvedFalse(),
                "blockedCount", blockedIpRepository.count(),
                "avgLatencyMs", avgLatencyMs,
                "recentLogs", recentLogs,
                "recentAlerts", recentAlerts,
                "chartLabels", chartLabels,
                "normalCounts", normalCounts,
                "threatCounts", threatCounts
        );
    }
}
