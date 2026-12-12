package com.playnova.modules.competitions.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.repository.CompetitionRepository;
import com.playnova.modules.sports.service.SportService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CompetitionService {

	private final CompetitionRepository competitionRepository;
	private final SportService sportService;

	public CompetitionService(CompetitionRepository competitionRepository, SportService sportService) {
		this.competitionRepository = competitionRepository;
		this.sportService = sportService;
	}

	public List<Competition> list(String sportId) {
		if (sportId == null || sportId.isBlank()) {
			return competitionRepository.findByActiveTrue();
		}
		return competitionRepository.findBySportIdAndActiveTrue(sportId);
	}

	public Competition get(String id) {
		return competitionRepository.findById(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Competition not found", HttpStatus.NOT_FOUND));
	}

	public Competition create(Competition competition) {
		sportService.getById(competition.getSportId());
		competition.setCode(competition.getCode().toUpperCase());
		competitionRepository.findBySportIdAndCodeIgnoreCase(competition.getSportId(), competition.getCode())
				.ifPresent(existing -> {
					throw new PlaynovaException(ErrorCode.CONFLICT, "Competition code already exists for sport", HttpStatus.CONFLICT);
				});
		return competitionRepository.save(competition);
	}
}
