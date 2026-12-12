package com.playnova.integrations.sports;

import java.util.List;
import java.util.Map;

public interface PlayerPerformanceProvider {
	String providerCode();
	List<Map<String, Object>> fetchPerformances(String externalMatchId);
}
