package com.example.shelfmaster.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfigurace Swagger/OpenAPI dokumentace pro REST API.
 */
@Configuration
public class SwaggerConfig {
    /**
     * Vytváří bean {@link OpenAPI} s vlastními metadaty.
     * Používá se k vygenerování API dokumentace.
     *
     * @return nakonfigurovaný {@link OpenAPI} objekt
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library API")
                        .version("1.0")
                        .description("API documentation for the library application."));
    }
}

