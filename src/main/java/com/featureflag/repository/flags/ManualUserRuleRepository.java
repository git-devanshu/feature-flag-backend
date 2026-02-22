package com.featureflag.repository.flags;

import com.featureflag.model.flags.ManualUserRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ManualUserRuleRepository extends JpaRepository<ManualUserRule, String> {
    List<ManualUserRule> findAllByFlagId(String flagId);
    void deleteByFlagId(String flagId);
    Optional<ManualUserRule> findByFlagIdAndUserId(String flagId, String userId);
}
