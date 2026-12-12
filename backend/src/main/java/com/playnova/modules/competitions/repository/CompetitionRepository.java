package com.playnova.modules.competitions.repository;

import com.playnova.modules.competitions.model.Competition;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CompetitionRepository extends MongoRepository<Competition, String> {
	List<Competition> findBySportIdAndActiveTrue(String sportId);
	List<Competition> findByActiveTrue();
	Optional<Competition> findBySportIdAndCodeIgnoreCase(String sportId, String code);
}
