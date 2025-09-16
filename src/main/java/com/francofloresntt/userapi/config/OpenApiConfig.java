package com.francofloresntt.userapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI userApi() {
        return new OpenAPI().info(new Info()
                .title("User API - Evaluación Java")
                .description("API RESTful de usuarios")
                .version("v1.0.0"));
    }
}
