package com.playnova.integrations.sports;

import com.playnova.integrations.sports.model.ProviderPlayer;
import java.util.List;

public interface PlayerProvider {
	String providerCode();
	List<ProviderPlayer> fetchPlayers(String sportCode, String teamShortName);
}
