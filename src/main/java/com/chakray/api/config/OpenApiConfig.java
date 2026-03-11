package com.chakray.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chakrayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Chakray REST API")
                        .description("REST API – Boris Ramírez | Java Developer Jr-Mid Assessment")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Boris Ramírez")
                                .email("boris@example.com")));
    }
}
