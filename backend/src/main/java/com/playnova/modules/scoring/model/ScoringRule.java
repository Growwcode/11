package com.playnova.modules.scoring.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "scoring_rules")
@CompoundIndex(name = "sport_version_unique", def = "{'sportCode': 1, 'version': 1}", unique = true)
public class ScoringRule {

	@Id
	private String id;
	private String sportCode;
	private String version;
	private boolean active = true;
	private Map<String, Double> eventPoints = new HashMap<>();
	private Map<String, Object> teamRules = new HashMap<>();

	@CreatedDate
	private Instant createdAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSportCode() {
		return sportCode;
	}

	public void setSportCode(String sportCode) {
		this.sportCode = sportCode;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Map<String, Double> getEventPoints() {
		return eventPoints;
	}

	public void setEventPoints(Map<String, Double> eventPoints) {
		this.eventPoints = eventPoints;
	}

	public Map<String, Object> getTeamRules() {
		return teamRules;
	}

	public void setTeamRules(Map<String, Object> teamRules) {
		this.teamRules = teamRules;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}
