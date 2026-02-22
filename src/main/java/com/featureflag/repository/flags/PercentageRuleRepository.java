package com.featureflag.repository.flags;

import com.featureflag.model.flags.PercentageRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PercentageRuleRepository extends JpaRepository<PercentageRule, String> {
    Optional<PercentageRule> findByFlagId(String flagId);
}
