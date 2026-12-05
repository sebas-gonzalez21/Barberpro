package com.barberpro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * Configuracion de OpenAPI / Swagger para documentar la API REST de BarberPro.
 * En producción, proteger el endpoint /swagger-ui.html para acceso solo de administradores.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        String jwtSchemeName = "bearerAuth";

        return new OpenAPI()
                .addServersItem(new Server().url("/api").description("Servidor de desarrollo"))
                .info(new Info()
                        .title("BarberPro API")
                        .version("1.0")
                        .description("API REST para gestion de barberia: clientes, barberos, servicios, citas, pagos, historial y reportes."))
                .addSecurityItem(new SecurityRequirement().addList(jwtSchemeName))
                .components(new Components()
                        .addSecuritySchemes(jwtSchemeName,
                                new SecurityScheme()
                                        .name(jwtSchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Ingrese el token JWT precedido por la palabra Bearer. Ejemplo: Bearer <token>")));
    }
}
