package com.App.TaskTracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("AI Tracker API")
                .description("API REST générique pour suivre des activités, des catégories et des statistiques de temps.")
                .version("1.0.0"));
    }
}
