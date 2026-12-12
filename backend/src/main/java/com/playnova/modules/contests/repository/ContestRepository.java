package com.playnova.modules.contests.repository;

import com.playnova.modules.contests.model.Contest;
import com.playnova.modules.contests.model.ContestStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ContestRepository extends MongoRepository<Contest, String> {
	List<Contest> findByMatchIdAndStatusAndSoftDeletedFalse(String matchId, ContestStatus status);
	List<Contest> findByStatusAndSoftDeletedFalse(ContestStatus status);
	List<Contest> findBySoftDeletedFalse();
}
