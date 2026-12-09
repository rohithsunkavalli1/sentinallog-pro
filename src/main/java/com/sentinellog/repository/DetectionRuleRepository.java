package com.sentinellog.repository;

import com.sentinellog.model.DetectionRule;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetectionRuleRepository extends JpaRepository<DetectionRule, Long> {
    Optional<DetectionRule> findByRuleKey(String ruleKey);
    List<DetectionRule> findAllByOrderByIdAsc();
    long countByEnabledTrue();
}
