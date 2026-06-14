package com.satcom.task_management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Task Management API")
                        .description("A simplified backend for a Task Management System. " +
                                "Supports creating, updating, retrieving, and deleting tasks.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Satcom")
                                .email("support@satcom.com")));
    }
}
