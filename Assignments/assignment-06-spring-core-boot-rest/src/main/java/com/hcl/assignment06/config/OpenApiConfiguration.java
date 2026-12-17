package com.hcl.assignment06.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI studentManagementOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Student Management API")
                .version("1.0.0")
                .description("REST API for creating, retrieving, updating, and deleting student records."));
    }
}
