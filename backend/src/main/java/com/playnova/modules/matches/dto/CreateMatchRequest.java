package com.playnova.modules.matches.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class CreateMatchRequest {

	@NotBlank
	private String sportId;

	@NotBlank
	private String competitionId;

	@NotBlank
	private String homeTeamId;

	@NotBlank
	private String awayTeamId;

	@NotNull
	private Instant startTime;

	private String venue;
	private List<String> squadPlayerIds;
	private Map<String, Object> fantasyConfig;
	private String notes;

	public String getSportId() {
		return sportId;
	}

	public void setSportId(String sportId) {
		this.sportId = sportId;
	}

	public String getCompetitionId() {
		return competitionId;
	}

	public void setCompetitionId(String competitionId) {
		this.competitionId = competitionId;
	}

	public String getHomeTeamId() {
		return homeTeamId;
	}

	public void setHomeTeamId(String homeTeamId) {
		this.homeTeamId = homeTeamId;
	}

	public String getAwayTeamId() {
		return awayTeamId;
	}

	public void setAwayTeamId(String awayTeamId) {
		this.awayTeamId = awayTeamId;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public void setStartTime(Instant startTime) {
		this.startTime = startTime;
	}

	public String getVenue() {
		return venue;
	}

	public void setVenue(String venue) {
		this.venue = venue;
	}

	public List<String> getSquadPlayerIds() {
		return squadPlayerIds;
	}

	public void setSquadPlayerIds(List<String> squadPlayerIds) {
		this.squadPlayerIds = squadPlayerIds;
	}

	public Map<String, Object> getFantasyConfig() {
		return fantasyConfig;
	}

	public void setFantasyConfig(Map<String, Object> fantasyConfig) {
		this.fantasyConfig = fantasyConfig;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}
