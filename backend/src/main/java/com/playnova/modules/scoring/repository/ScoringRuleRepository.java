package com.playnova.modules.scoring.repository;

import com.playnova.modules.scoring.model.ScoringRule;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ScoringRuleRepository extends MongoRepository<ScoringRule, String> {
	Optional<ScoringRule> findBySportCodeAndActiveTrue(String sportCode);
	Optional<ScoringRule> findBySportCodeAndVersion(String sportCode, String version);
}
