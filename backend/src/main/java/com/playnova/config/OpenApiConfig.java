package com.playnova.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI playnovaOpenApi(PlaynovaProperties properties) {
		return new OpenAPI()
				.info(new Info()
						.title("PLAYNOVA API")
						.description("Sponsor-funded sports competition platform API. No deposits, no betting, no user-funded prize pools.")
						.version(properties.getApp().getVersion())
						.contact(new Contact().name("PLAYNOVA Platform").email("platform@playnova.local"))
						.license(new License().name("Proprietary")));
	}
}
