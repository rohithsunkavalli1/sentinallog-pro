package com.sentinellog.repository;

import com.sentinellog.model.ApiLog;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiLogRepository extends JpaRepository<ApiLog, Long> {
    List<ApiLog> findTop50ByOrderByTimestampDesc();
    long countByIpAddressAndTimestampAfter(String ipAddress, Instant after);
    long countByIpAddressAndStatusCodeInAndTimestampAfter(String ipAddress, List<Integer> statusCodes, Instant after);
}
