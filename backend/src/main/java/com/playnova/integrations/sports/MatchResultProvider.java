package com.playnova.integrations.sports;

import java.util.Map;
import java.util.Optional;

public interface MatchResultProvider {
	String providerCode();
	Optional<Map<String, Object>> fetchResult(String externalMatchId);
}
