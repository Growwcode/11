package com.playnova.modules.players.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.repository.PlayerRepository;
import com.playnova.modules.sports.service.SportService;
import com.playnova.modules.teams.service.TeamService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

	private final PlayerRepository playerRepository;
	private final SportService sportService;
	private final TeamService teamService;

	public PlayerService(PlayerRepository playerRepository, SportService sportService, TeamService teamService) {
		this.playerRepository = playerRepository;
		this.sportService = sportService;
		this.teamService = teamService;
	}

	public Page<Player> search(String sportId, String role, String q, int page, int size) {
		PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("fullName"));
		if (q != null && !q.isBlank()) {
			return playerRepository.findBySportIdAndFullNameContainingIgnoreCase(sportId, q.trim(), pageable);
		}
		if (role != null && !role.isBlank()) {
			return playerRepository.findBySportIdAndRoleIgnoreCase(sportId, role.trim(), pageable);
		}
		return playerRepository.findBySportId(sportId, pageable);
	}

	public List<Player> listByTeam(String teamId) {
		return playerRepository.findByRealTeamId(teamId);
	}

	public List<Player> findByIds(Collection<String> ids) {
		return playerRepository.findByIdIn(ids);
	}

	public Player get(String id) {
		return playerRepository.findById(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Player not found", HttpStatus.NOT_FOUND));
	}

	public Player create(Player player) {
		sportService.getById(player.getSportId());
		teamService.get(player.getRealTeamId());
		player.setRole(player.getRole().toUpperCase());
		return playerRepository.save(player);
	}

	public Player update(String id, Map<String, Object> updates) {
		Player player = get(id);
		if (updates.containsKey("fullName")) {
			player.setFullName(String.valueOf(updates.get("fullName")));
		}
		if (updates.containsKey("role")) {
			player.setRole(String.valueOf(updates.get("role")).toUpperCase());
		}
		if (updates.containsKey("credits")) {
			player.setCredits(Double.parseDouble(String.valueOf(updates.get("credits"))));
		}
		if (updates.containsKey("available")) {
			player.setAvailable(Boolean.parseBoolean(String.valueOf(updates.get("available"))));
		}
		if (updates.containsKey("realTeamId")) {
			teamService.get(String.valueOf(updates.get("realTeamId")));
			player.setRealTeamId(String.valueOf(updates.get("realTeamId")));
		}
		return playerRepository.save(player);
	}
}
