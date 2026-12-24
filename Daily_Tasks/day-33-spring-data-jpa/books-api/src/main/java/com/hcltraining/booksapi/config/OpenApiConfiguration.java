package com.hcltraining.booksapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI booksOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Books API")
                .version("1.0.0")
                .description("Day 31 API contract for the Books service. Supports catalog CRUD, title search, author browsing, JSON/XML representations, and validation ProblemDetail responses."));
    }
}
