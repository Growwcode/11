package com.playnova.modules.contests.model;

import com.playnova.modules.matches.model.LegalApprovalStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "contests")
@CompoundIndex(name = "match_status_idx", def = "{'matchId': 1, 'status': 1}")
public class Contest {

	@Id
	private String id;

	@Indexed
	private String matchId;

	private String name;
	private ContestType type = ContestType.SMALL_LEAGUE;
	private int participantLimit = 10000;
	private int participantCount;
	private String sponsorId;
	private String campaignId;
	private List<String> rewardIds = new ArrayList<>();
	/** Always zero. Enforced server-side. */
	private double entryFee = 0;
	private Instant startTime;
	private Instant deadline;
	private ContestStatus status = ContestStatus.DRAFT;
	private LegalApprovalStatus legalApprovalStatus = LegalApprovalStatus.DRAFT;
	private String rules;
	private String rewardDescription;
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

	public String getMatchId() {
		return matchId;
	}

	public void setMatchId(String matchId) {
		this.matchId = matchId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public ContestType getType() {
		return type;
	}

	public void setType(ContestType type) {
		this.type = type;
	}

	public int getParticipantLimit() {
		return participantLimit;
	}

	public void setParticipantLimit(int participantLimit) {
		this.participantLimit = participantLimit;
	}

	public int getParticipantCount() {
		return participantCount;
	}

	public void setParticipantCount(int participantCount) {
		this.participantCount = participantCount;
	}

	public String getSponsorId() {
		return sponsorId;
	}

	public void setSponsorId(String sponsorId) {
		this.sponsorId = sponsorId;
	}

	public String getCampaignId() {
		return campaignId;
	}

	public void setCampaignId(String campaignId) {
		this.campaignId = campaignId;
	}

	public List<String> getRewardIds() {
		return rewardIds;
	}

	public void setRewardIds(List<String> rewardIds) {
		this.rewardIds = rewardIds;
	}

	public double getEntryFee() {
		return entryFee;
	}

	public void setEntryFee(double entryFee) {
		this.entryFee = entryFee;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public void setStartTime(Instant startTime) {
		this.startTime = startTime;
	}

	public Instant getDeadline() {
		return deadline;
	}

	public void setDeadline(Instant deadline) {
		this.deadline = deadline;
	}

	public ContestStatus getStatus() {
		return status;
	}

	public void setStatus(ContestStatus status) {
		this.status = status;
	}

	public LegalApprovalStatus getLegalApprovalStatus() {
		return legalApprovalStatus;
	}

	public void setLegalApprovalStatus(LegalApprovalStatus legalApprovalStatus) {
		this.legalApprovalStatus = legalApprovalStatus;
	}

	public String getRules() {
		return rules;
	}

	public void setRules(String rules) {
		this.rules = rules;
	}

	public String getRewardDescription() {
		return rewardDescription;
	}

	public void setRewardDescription(String rewardDescription) {
		this.rewardDescription = rewardDescription;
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
}
