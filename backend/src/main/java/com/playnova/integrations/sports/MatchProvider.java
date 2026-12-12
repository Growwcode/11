package com.playnova.integrations.sports;

import com.playnova.integrations.sports.model.ProviderMatch;
import java.util.List;

public interface MatchProvider {
	String providerCode();
	List<ProviderMatch> fetchUpcomingMatches(String sportCode);
}
