package com.playnova.modules.platform;

import com.playnova.common.ApiResponse;
import com.playnova.config.PlaynovaProperties;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/platform")
public class PlatformHealthController {

	private final MongoTemplate mongoTemplate;
	private final StringRedisTemplate stringRedisTemplate;
	private final PlaynovaProperties properties;
	private final Environment environment;

	public PlatformHealthController(
			MongoTemplate mongoTemplate,
			StringRedisTemplate stringRedisTemplate,
			PlaynovaProperties properties,
			Environment environment
	) {
		this.mongoTemplate = mongoTemplate;
		this.stringRedisTemplate = stringRedisTemplate;
		this.properties = properties;
		this.environment = environment;
	}

	@GetMapping("/health")
	public ApiResponse<Map<String, Object>> health() {
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", "UP");
		payload.put("service", properties.getApp().getName());
		payload.put("version", properties.getApp().getVersion());
		payload.put("environment", String.join(",", environment.getActiveProfiles()));
		payload.put("mongodb", probeMongo());
		payload.put("redis", probeRedis());
		payload.put("timezone", properties.getApp().getDisplayTimezone());
		payload.put("cashPrizesEnabled", properties.getCompliance().isCashPrizesEnabled());
		payload.put("legalApprovalRequired", properties.getCompliance().isRequireLegalApprovalBeforePublish());
		return ApiResponse.ok(payload);
	}

	private String probeMongo() {
		try {
			mongoTemplate.getDb().runCommand(org.bson.Document.parse("{ ping: 1 }"));
			return "UP";
		} catch (Exception ex) {
			return "DOWN";
		}
	}

	private String probeRedis() {
		try {
			stringRedisTemplate.hasKey("playnova:health:probe");
			return "UP";
		} catch (Exception ex) {
			return "DOWN";
		}
	}
}
