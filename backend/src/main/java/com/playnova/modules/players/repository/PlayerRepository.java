package com.playnova.modules.players.repository;

import com.playnova.modules.players.model.Player;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlayerRepository extends MongoRepository<Player, String> {
	List<Player> findByRealTeamId(String realTeamId);
	List<Player> findBySportId(String sportId);
	List<Player> findByIdIn(Collection<String> ids);
	Page<Player> findBySportId(String sportId, Pageable pageable);
	Page<Player> findBySportIdAndRoleIgnoreCase(String sportId, String role, Pageable pageable);
	Page<Player> findBySportIdAndFullNameContainingIgnoreCase(String sportId, String name, Pageable pageable);
}
