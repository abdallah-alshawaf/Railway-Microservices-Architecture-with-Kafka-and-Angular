package com.railway.train.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SwaggerConfig - Configuration for Springdoc OpenAPI (Swagger).
 * Generates interactive API documentation for the service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Train Service API")
                        .version("1.0.0")
                        .description("REST API for managing trains and routes in the Railway Ticketing Platform"));
    }
}
