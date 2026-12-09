package com.sentinellog.repository;

import com.sentinellog.model.SecurityAlert;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityAlertRepository extends JpaRepository<SecurityAlert, Long> {
    List<SecurityAlert> findTop20ByOrderByCreatedAtDesc();
    long countByResolvedFalse();
}
