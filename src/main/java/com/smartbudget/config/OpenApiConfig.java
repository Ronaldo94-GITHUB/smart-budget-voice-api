package com.smartbudget.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartBudgetOpenApi() {
        return new OpenAPI()
                .info(
                    new Info()
                        .title("Smart Budget Voice API")
                        .version("1.0.0")
                        .description(
                            """
                            API de orcamento financeiro com
                            Spring Boot, Spring AI, Gemini,
                            Tool Calling, Speech-to-Text
                            e Text-to-Speech.
                            """
                        )
                );
    }
}