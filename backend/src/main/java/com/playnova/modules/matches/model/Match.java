package com.playnova.modules.matches.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "matches")
@CompoundIndex(name = "sport_start_idx", def = "{'sportId': 1, 'startTime': 1}")
@CompoundIndex(name = "status_start_idx", def = "{'status': 1, 'startTime': 1}")
public class Match {

	@Id
	private String id;

	@Indexed
	private String sportId;

	@Indexed
	private String competitionId;

	private String homeTeamId;
	private String awayTeamId;
	private Instant startTime;
	private String venue;
	private MatchStatus status = MatchStatus.UPCOMING;
	private LegalApprovalStatus legalApprovalStatus = LegalApprovalStatus.DRAFT;
	private boolean published;
	private String dataProvider = "DEV";
	private String externalMatchId;
	private int resultVersion;
	private Map<String, Object> score = new HashMap<>();
	private Map<String, Object> fantasyConfig = new HashMap<>();
	private List<String> squadPlayerIds = new ArrayList<>();
	private String notes;

	@CreatedDate
	private Instant createdAt;

	@LastModifiedDate
	private Instant updatedAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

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

	public MatchStatus getStatus() {
		return status;
	}

	public void setStatus(MatchStatus status) {
		this.status = status;
	}

	public LegalApprovalStatus getLegalApprovalStatus() {
		return legalApprovalStatus;
	}

	public void setLegalApprovalStatus(LegalApprovalStatus legalApprovalStatus) {
		this.legalApprovalStatus = legalApprovalStatus;
	}

	public boolean isPublished() {
		return published;
	}

	public void setPublished(boolean published) {
		this.published = published;
	}

	public String getDataProvider() {
		return dataProvider;
	}

	public void setDataProvider(String dataProvider) {
		this.dataProvider = dataProvider;
	}

	public String getExternalMatchId() {
		return externalMatchId;
	}

	public void setExternalMatchId(String externalMatchId) {
		this.externalMatchId = externalMatchId;
	}

	public int getResultVersion() {
		return resultVersion;
	}

	public void setResultVersion(int resultVersion) {
		this.resultVersion = resultVersion;
	}

	public Map<String, Object> getScore() {
		return score;
	}

	public void setScore(Map<String, Object> score) {
		this.score = score;
	}

	public Map<String, Object> getFantasyConfig() {
		return fantasyConfig;
	}

	public void setFantasyConfig(Map<String, Object> fantasyConfig) {
		this.fantasyConfig = fantasyConfig;
	}

	public List<String> getSquadPlayerIds() {
		return squadPlayerIds;
	}

	public void setSquadPlayerIds(List<String> squadPlayerIds) {
		this.squadPlayerIds = squadPlayerIds;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
}
