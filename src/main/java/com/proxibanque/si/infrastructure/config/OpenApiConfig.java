// Modification : Nathan — 2026-12-18 12:22 — création de la config Swagger / OpenAPI
package com.proxibanque.si.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger UI : http://localhost:8080/swagger-ui.html (JSON : /v3/api-docs)
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI proxiBanqueOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ProxiBanqueSI API")
                .version("v1")
                .description("Agence ProxiBanque : clients, comptes, cartes, virements, simulations de crédit et audit."));
    }
}
