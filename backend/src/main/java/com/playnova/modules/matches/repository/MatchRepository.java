package com.playnova.modules.matches.repository;

import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.model.MatchStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatchRepository extends MongoRepository<Match, String> {
	Page<Match> findByPublishedTrue(Pageable pageable);
	Page<Match> findByPublishedTrueAndSportId(String sportId, Pageable pageable);
	Page<Match> findByPublishedTrueAndStatus(MatchStatus status, Pageable pageable);
	Page<Match> findByPublishedTrueAndSportIdAndStatus(String sportId, MatchStatus status, Pageable pageable);
	List<Match> findByPublishedTrueAndStatusInOrderByStartTimeAsc(List<MatchStatus> statuses);
	Optional<Match> findByExternalMatchIdAndDataProvider(String externalMatchId, String dataProvider);
}
