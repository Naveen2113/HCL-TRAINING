package com.example.booksapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 configuration for Swagger UI and /v3/api-docs specification generation.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Books API")
                        .version("1.0.0")
                        .description("RESTful API for managing books and authors. "
                                + "Supports JSON and XML content negotiation, Bean Validation, "
                                + "custom ISBN verification, and RFC 7807 ProblemDetail error responses.")
                        .contact(new Contact()
                                .name("HCL Training - Books API Team")
                                .email("books-api@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development server")))
                .tags(List.of(
                        new Tag().name("Books").description("CRUD, search, pagination, and borrowing operations for books"),
                        new Tag().name("Authors").description("CRUD operations for authors and their books"),
                        new Tag().name("Categories").description("CRUD operations for book categories")));
    }
}
