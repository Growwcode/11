package com.playnova.modules.scoring.model;

import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "score_events")
@CompoundIndex(name = "idempotency_unique", def = "{'idempotencyKey': 1}", unique = true)
public class ScoreEvent {

	@Id
	private String id;

	@Indexed
	private String matchId;

	@Indexed
	private String playerId;

	private String eventType;
	private double rawPoints;
	private String scoringVersion;
	private String idempotencyKey;
	private String source;

	@CreatedDate
	private Instant createdAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMatchId() {
		return matchId;
	}

	public void setMatchId(String matchId) {
		this.matchId = matchId;
	}

	public String getPlayerId() {
		return playerId;
	}

	public void setPlayerId(String playerId) {
		this.playerId = playerId;
	}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public double getRawPoints() {
		return rawPoints;
	}

	public void setRawPoints(double rawPoints) {
		this.rawPoints = rawPoints;
	}

	public String getScoringVersion() {
		return scoringVersion;
	}

	public void setScoringVersion(String scoringVersion) {
		this.scoringVersion = scoringVersion;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}
