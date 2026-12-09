package com.sentinellog.repository;

import com.sentinellog.model.BlockedIp;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedIpRepository extends JpaRepository<BlockedIp, Long> {
    boolean existsByIpAddress(String ipAddress);
    Optional<BlockedIp> findByIpAddress(String ipAddress);
    List<BlockedIp> findByIpAddressContainingIgnoreCaseOrderByBlockedAtDesc(String query);
}
