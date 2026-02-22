package com.featureflag.repository.flags;

import com.featureflag.model.flags.IPRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IPRuleRepository extends JpaRepository<IPRule, String> {
    Optional<IPRule> findByFlagId(String flagId);
}
