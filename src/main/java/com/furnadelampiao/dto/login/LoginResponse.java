package com.furnadelampiao.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acesso emitido no login")
public record LoginResponse(
        @Schema(description = "Token JWT assinado", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiJ9.assinatura")
        String accessToken,
        @Schema(description = "Tipo do token; use no header Authorization", example = "Bearer")
        String tokenType,
        @Schema(description = "Validade do token em segundos", example = "3600")
        long expiresIn
) {
}
