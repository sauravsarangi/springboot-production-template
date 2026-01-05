package com.example.saurav.template.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot Production Template API")
                        .version("0.1.0")
                        .description("Template API with OpenAPI, tracing, metrics, and structured logging"));
    }
}
