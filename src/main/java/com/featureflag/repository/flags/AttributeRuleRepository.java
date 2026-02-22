package com.featureflag.repository.flags;

import com.featureflag.model.flags.AttributeRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AttributeRuleRepository extends JpaRepository<AttributeRule, String> {
    Optional<AttributeRule> findByFlagId(String flagId);
}
