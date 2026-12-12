package com.playnova.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

@Configuration
public class RedisConfig {

	@Value("${REDIS_URL:}")
	private String redisUrl;

	@Value("${spring.data.redis.host:localhost}")
	private String host;

	@Value("${spring.data.redis.port:6379}")
	private int port;

	@Value("${spring.data.redis.password:}")
	private String password;

	@Bean
	public RedisConnectionFactory redisConnectionFactory() {
		if (StringUtils.hasText(redisUrl)) {
			return new LettuceConnectionFactory(parseUrl(redisUrl.trim()));
		}
		RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
		if (StringUtils.hasText(password)) {
			config.setPassword(password);
		}
		return new LettuceConnectionFactory(config);
	}

	@Bean
	public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
		return new StringRedisTemplate(connectionFactory);
	}

	private static RedisStandaloneConfiguration parseUrl(String url) {
		// redis://[:password@]host:port[/db]  or  rediss://...
		String normalized = url.replaceFirst("^rediss?://", "");
		String userInfo = null;
		String hostPort = normalized;
		int at = normalized.lastIndexOf('@');
		if (at >= 0) {
			userInfo = normalized.substring(0, at);
			hostPort = normalized.substring(at + 1);
		}
		int slash = hostPort.indexOf('/');
		if (slash >= 0) {
			hostPort = hostPort.substring(0, slash);
		}
		String host = hostPort;
		int port = 6379;
		int colon = hostPort.lastIndexOf(':');
		if (colon >= 0) {
			host = hostPort.substring(0, colon);
			port = Integer.parseInt(hostPort.substring(colon + 1));
		}
		RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
		if (userInfo != null && !userInfo.isBlank()) {
			String pwd = userInfo;
			int colonPwd = userInfo.indexOf(':');
			if (colonPwd >= 0) {
				pwd = userInfo.substring(colonPwd + 1);
			}
			if (!pwd.isBlank()) {
				config.setPassword(pwd);
			}
		}
		return config;
	}
}
