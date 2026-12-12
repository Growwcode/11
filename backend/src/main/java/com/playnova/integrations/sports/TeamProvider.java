package com.playnova.integrations.sports;

import com.playnova.integrations.sports.model.ProviderTeam;
import java.util.List;

public interface TeamProvider {
	String providerCode();
	List<ProviderTeam> fetchTeams(String sportCode);
}
