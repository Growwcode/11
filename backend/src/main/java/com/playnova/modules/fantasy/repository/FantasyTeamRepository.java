package com.playnova.modules.fantasy.repository;

import com.playnova.modules.fantasy.model.FantasyTeam;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FantasyTeamRepository extends MongoRepository<FantasyTeam, String> {
	Optional<FantasyTeam> findByUserIdAndMatchIdAndSoftDeletedFalse(String userId, String matchId);
	List<FantasyTeam> findByUserIdAndSoftDeletedFalse(String userId);
	List<FantasyTeam> findByMatchIdAndSoftDeletedFalse(String matchId);
	Optional<FantasyTeam> findByIdAndUserIdAndSoftDeletedFalse(String id, String userId);
}
