package com.playnova.modules.teams.repository;

import com.playnova.modules.teams.model.RealTeam;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RealTeamRepository extends MongoRepository<RealTeam, String> {
	List<RealTeam> findBySportIdAndActiveTrue(String sportId);
	Optional<RealTeam> findBySportIdAndShortNameIgnoreCase(String sportId, String shortName);
	List<RealTeam> findByIdIn(List<String> ids);
}
