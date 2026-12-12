package com.playnova.modules.sports.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.repository.SportRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class SportService {

	private final SportRepository sportRepository;

	public SportService(SportRepository sportRepository) {
		this.sportRepository = sportRepository;
	}

	public List<Sport> listEnabled() {
		return sportRepository.findByEnabledTrue();
	}

	public List<Sport> listAll() {
		return sportRepository.findAll();
	}

	public Sport getById(String id) {
		return sportRepository.findById(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Sport not found", HttpStatus.NOT_FOUND));
	}

	public Sport getByCode(String code) {
		return sportRepository.findByCodeIgnoreCase(code)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Sport not found", HttpStatus.NOT_FOUND));
	}

	public Sport create(Sport sport) {
		if (sportRepository.existsByCodeIgnoreCase(sport.getCode())) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Sport code already exists", HttpStatus.CONFLICT);
		}
		sport.setCode(sport.getCode().toUpperCase());
		return sportRepository.save(sport);
	}

	public Sport update(String id, Map<String, Object> updates) {
		Sport sport = getById(id);
		if (updates.containsKey("name")) {
			sport.setName(String.valueOf(updates.get("name")));
		}
		if (updates.containsKey("description")) {
			sport.setDescription(String.valueOf(updates.get("description")));
		}
		if (updates.containsKey("enabled")) {
			sport.setEnabled(Boolean.parseBoolean(String.valueOf(updates.get("enabled"))));
		}
		if (updates.get("playerRoles") instanceof List<?> roles) {
			sport.setPlayerRoles(roles.stream().map(String::valueOf).toList());
		}
		if (updates.get("settings") instanceof Map<?, ?> settings) {
			@SuppressWarnings("unchecked")
			Map<String, Object> cast = (Map<String, Object>) settings;
			sport.setSettings(cast);
		}
		if (updates.get("scoringCategories") instanceof Map<?, ?> scoring) {
			@SuppressWarnings("unchecked")
			Map<String, Object> cast = (Map<String, Object>) scoring;
			sport.setScoringCategories(cast);
		}
		return sportRepository.save(sport);
	}
}
