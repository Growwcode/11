package com.playnova.modules.fantasy.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fantasy_teams")
@CompoundIndex(name = "user_match_unique", def = "{'userId': 1, 'matchId': 1}", unique = true)
public class FantasyTeam {

	@Id
	private String id;

	@Indexed
	private String userId;

	@Indexed
	private String matchId;

	@Indexed
	private String sportId;

	private List<String> selectedPlayers = new ArrayList<>();
	private String captainId;
	private String viceCaptainId;
	private double totalCredits;
	private String validationStatus = "DRAFT";
	private Instant lockedAt;
	private String scoringVersion = "v1";
	private double points;
	private boolean softDeleted;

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

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getMatchId() {
		return matchId;
	}

	public void setMatchId(String matchId) {
		this.matchId = matchId;
	}

	public String getSportId() {
		return sportId;
	}

	public void setSportId(String sportId) {
		this.sportId = sportId;
	}

	public List<String> getSelectedPlayers() {
		return selectedPlayers;
	}

	public void setSelectedPlayers(List<String> selectedPlayers) {
		this.selectedPlayers = selectedPlayers;
	}

	public String getCaptainId() {
		return captainId;
	}

	public void setCaptainId(String captainId) {
		this.captainId = captainId;
	}

	public String getViceCaptainId() {
		return viceCaptainId;
	}

	public void setViceCaptainId(String viceCaptainId) {
		this.viceCaptainId = viceCaptainId;
	}

	public double getTotalCredits() {
		return totalCredits;
	}

	public void setTotalCredits(double totalCredits) {
		this.totalCredits = totalCredits;
	}

	public String getValidationStatus() {
		return validationStatus;
	}

	public void setValidationStatus(String validationStatus) {
		this.validationStatus = validationStatus;
	}

	public Instant getLockedAt() {
		return lockedAt;
	}

	public void setLockedAt(Instant lockedAt) {
		this.lockedAt = lockedAt;
	}

	public String getScoringVersion() {
		return scoringVersion;
	}

	public void setScoringVersion(String scoringVersion) {
		this.scoringVersion = scoringVersion;
	}

	public double getPoints() {
		return points;
	}

	public void setPoints(double points) {
		this.points = points;
	}

	public boolean isSoftDeleted() {
		return softDeleted;
	}

	public void setSoftDeleted(boolean softDeleted) {
		this.softDeleted = softDeleted;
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

	public boolean isLocked() {
		return lockedAt != null;
	}
}
