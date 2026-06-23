package edu.rutmiit.demo.coworkingapicontract.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(title = "Coworking Rental API", version = "1.0.0",
                description = "API для аренды рабочих пространств и управления бронированиями в коворкинге"),
        servers = {@Server(url = "http://localhost:8080", description = "Local development")})
@SecurityScheme(
        name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "JWT Bearer token"
)
public final class CoworkingApiContractConfig {

    public static final String SECURITY_SCHEME_BEARER = "bearerAuth";

    private CoworkingApiContractConfig() {
    }
}
