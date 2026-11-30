package com.furnadelampiao.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Furna de Lampião",
                version = "1.0",
                description = "API REST do sistema de expedições científicas subterrâneas "
                        + "(Projeto TurmalinaPB). Autentique-se em POST /api/auth/login e use o "
                        + "botão Authorize com o accessToken retornado (sem o prefixo Bearer)."),
        security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
@SecurityScheme(
        name = OpenApiConfig.BEARER_AUTH,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtido em POST /api/auth/login.")
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";
}
