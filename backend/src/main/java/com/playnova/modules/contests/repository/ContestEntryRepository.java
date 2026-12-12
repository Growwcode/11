package com.playnova.modules.contests.repository;

import com.playnova.modules.contests.model.ContestEntry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ContestEntryRepository extends MongoRepository<ContestEntry, String> {
	Optional<ContestEntry> findByContestIdAndUserId(String contestId, String userId);
	List<ContestEntry> findByContestIdOrderByPointsDesc(String contestId);
	List<ContestEntry> findByUserId(String userId);
	List<ContestEntry> findByContestId(String contestId);
	List<ContestEntry> findByMatchId(String matchId);
	long countByContestId(String contestId);
}
