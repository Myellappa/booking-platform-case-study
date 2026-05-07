package com.bookingplatform.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI bookingPlatformOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Booking Platform API")
                        .version("1.0.0")
                        .description("""
                                Movie ticket booking platform case study API.
                                
                                Use this Swagger page to debug movie browsing, theatre setup, show search,
                                ticket booking, discount calculation, mock payment, and LLM architecture endpoints.
                                """)
                        .contact(new Contact()
                                .name("Booking Platform Team")
                                .email("support@example.com"))
                        .license(new License()
                                .name("Case Study Demo")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project README")
                        .url("https://github.com/your-user/booking-platform-case-study"));
    }

    @Bean
    GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("booking-platform")
                .pathsToMatch("/api/**")
                .build();
    }
}
