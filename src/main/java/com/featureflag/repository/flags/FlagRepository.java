package com.featureflag.repository.flags;

import com.featureflag.model.flags.Flag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FlagRepository extends JpaRepository<Flag, String> {
    List<Flag> findByEnvironmentId(String environmentId);
    Optional<Flag> findByEnvironmentIdAndFlagKey(String environmentId, String flagKey);
}
