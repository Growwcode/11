package com.playnova.modules.teams.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.sports.service.SportService;
import com.playnova.modules.teams.model.RealTeam;
import com.playnova.modules.teams.repository.RealTeamRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class TeamService {

	private final RealTeamRepository teamRepository;
	private final SportService sportService;

	public TeamService(RealTeamRepository teamRepository, SportService sportService) {
		this.teamRepository = teamRepository;
		this.sportService = sportService;
	}

	public List<RealTeam> listBySport(String sportId) {
		return teamRepository.findBySportIdAndActiveTrue(sportId);
	}

	public RealTeam get(String id) {
		return teamRepository.findById(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Team not found", HttpStatus.NOT_FOUND));
	}

	public RealTeam create(RealTeam team) {
		sportService.getById(team.getSportId());
		team.setShortName(team.getShortName().toUpperCase());
		teamRepository.findBySportIdAndShortNameIgnoreCase(team.getSportId(), team.getShortName())
				.ifPresent(existing -> {
					throw new PlaynovaException(ErrorCode.CONFLICT, "Team short name already exists", HttpStatus.CONFLICT);
				});
		return teamRepository.save(team);
	}

	public List<RealTeam> findByIds(List<String> ids) {
		return teamRepository.findByIdIn(ids);
	}
}
