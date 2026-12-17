package com.lms.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI lmsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Backend REST API")
                        .version("1.0.0")
                        .description("Learning Management System (LMS) Backend built with Java 17, Spring Boot 3, Spring Data JPA, and PostgreSQL. "
                                + "Errors follow RFC 9457 ProblemDetail format (application/problem+json) with timestamp and validationErrors fields.")
                        .contact(new Contact()
                                .name("LMS Backend Team")
                                .email("support@lms.example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(new Server().url("/").description("Default Server")));
    }
}
