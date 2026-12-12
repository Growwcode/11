package com.playnova;

import com.playnova.config.PlaynovaProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableMongoAuditing
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties(PlaynovaProperties.class)
public class PlaynovaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlaynovaApplication.class, args);
	}
}
