package com.playnova.modules.scoring.repository;

import com.playnova.modules.scoring.model.ScoreEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ScoreEventRepository extends MongoRepository<ScoreEvent, String> {
	Optional<ScoreEvent> findByIdempotencyKey(String idempotencyKey);
	List<ScoreEvent> findByMatchId(String matchId);
	List<ScoreEvent> findByMatchIdAndPlayerId(String matchId, String playerId);
}
