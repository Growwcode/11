package com.playnova.modules.fantasy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SaveFantasyTeamRequest {

	@NotBlank
	private String matchId;

	@NotEmpty
	@Size(min = 11, max = 11)
	private List<String> selectedPlayers;

	@NotBlank
	private String captainId;

	@NotBlank
	private String viceCaptainId;

	public String getMatchId() {
		return matchId;
	}

	public void setMatchId(String matchId) {
		this.matchId = matchId;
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
}
