package com.sentinellog.controller;

import com.sentinellog.model.ApiLog;
import com.sentinellog.model.BlockedIp;
import com.sentinellog.model.SecurityAlert;
import com.sentinellog.repository.ApiLogRepository;
import com.sentinellog.repository.BlockedIpRepository;
import com.sentinellog.repository.SecurityAlertRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/firewall")
public class FirewallController {

    private final ApiLogRepository apiLogRepository;
    private final BlockedIpRepository blockedIpRepository;
    private final SecurityAlertRepository securityAlertRepository;

    public FirewallController(ApiLogRepository apiLogRepository,
                              BlockedIpRepository blockedIpRepository,
                              SecurityAlertRepository securityAlertRepository) {
        this.apiLogRepository = apiLogRepository;
        this.blockedIpRepository = blockedIpRepository;
        this.securityAlertRepository = securityAlertRepository;
    }

    @GetMapping
    public String firewallPage(@RequestParam(value = "q", required = false) String query,
                               @RequestHeader(value = "HX-Request", required = false) String hxRequest,
                               Model model) {
        List<IpThreatSummary> summaries = buildIpSummaries(query);
        model.addAttribute("activePage", "firewall");
        model.addAttribute("ipList", summaries);
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("blockedCount", blockedIpRepository.count());

        if ("true".equalsIgnoreCase(hxRequest)) {
            return "firewall :: ipTableBody";
        }
        return "firewall";
    }

    @PostMapping("/block")
    @PreAuthorize("hasRole('ADMIN')")
    public String blockIp(@RequestParam String ipAddress,
                          @RequestParam(defaultValue = "Manual block from Firewall Manager") String reason,
                          Authentication auth,
                          Model model) {
        String ip = ipAddress.trim();
        if (!blockedIpRepository.existsByIpAddress(ip)) {
            blockedIpRepository.save(new BlockedIp(ip, reason, auth.getName()));
        }
        model.addAttribute("ip", buildSingleSummary(ip));
        return "firewall :: ipRow";
    }

    @PostMapping("/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    public String unblockIp(@RequestParam String ipAddress, Model model) {
        String ip = ipAddress.trim();
        blockedIpRepository.findByIpAddress(ip).ifPresent(blockedIpRepository::delete);
        model.addAttribute("ip", buildSingleSummary(ip));
        return "firewall :: ipRow";
    }

    private List<IpThreatSummary> buildIpSummaries(String query) {
        Map<String, Long> requestCounts = new LinkedHashMap<>();
        for (ApiLog log : apiLogRepository.findAll()) {
            requestCounts.merge(log.getIpAddress(), 1L, Long::sum);
        }

        Map<String, BlockedIp> blockedMap = new LinkedHashMap<>();
        for (BlockedIp blocked : blockedIpRepository.findAll()) {
            blockedMap.put(blocked.getIpAddress(), blocked);
            requestCounts.putIfAbsent(blocked.getIpAddress(), 0L);
        }

        Map<String, String> alertSeverityMap = new LinkedHashMap<>();
        for (SecurityAlert alert : securityAlertRepository.findAll()) {
            alertSeverityMap.merge(alert.getIpAddress(), alert.getSeverity(),
                    (a, b) -> "CRITICAL".equals(a) || "HIGH".equals(a) ? a : b);
        }

        String filter = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        return requestCounts.entrySet().stream()
                .filter(e -> filter.isEmpty() || e.getKey().toLowerCase(Locale.ROOT).contains(filter))
                .map(e -> {
                    String ip = e.getKey();
                    BlockedIp blocked = blockedMap.get(ip);
                    String threat = alertSeverityMap.getOrDefault(ip, blocked != null ? "HIGH" : "LOW");
                    return new IpThreatSummary(
                            ip,
                            e.getValue(),
                            threat,
                            blocked != null,
                            blocked != null ? blocked.getReason() : "—"
                    );
                })
                .sorted(Comparator.comparing(IpThreatSummary::blocked).reversed()
                        .thenComparing(IpThreatSummary::requestCount).reversed())
                .toList();
    }

    private IpThreatSummary buildSingleSummary(String ip) {
        long count = apiLogRepository.findAll().stream()
                .filter(l -> l.getIpAddress().equals(ip))
                .count();
        Optional<BlockedIp> blocked = blockedIpRepository.findByIpAddress(ip);
        String threat = securityAlertRepository.findAll().stream()
                .filter(a -> a.getIpAddress().equals(ip))
                .map(SecurityAlert::getSeverity)
                .findFirst()
                .orElse(blocked.isPresent() ? "HIGH" : "LOW");

        return new IpThreatSummary(
                ip,
                count,
                threat,
                blocked.isPresent(),
                blocked.map(BlockedIp::getReason).orElse("—")
        );
    }

    public record IpThreatSummary(
            String ipAddress,
            long requestCount,
            String threatLevel,
            boolean blocked,
            String reason
    ) {
    }
}
