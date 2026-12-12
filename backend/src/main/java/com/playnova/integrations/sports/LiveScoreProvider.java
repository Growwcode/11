package com.playnova.integrations.sports;

import java.util.Map;
import java.util.Optional;

public interface LiveScoreProvider {
	String providerCode();
	Optional<Map<String, Object>> fetchLiveScore(String externalMatchId);
}
