package com.furnadelampiao.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de login")
public record LoginRequest(
        @Schema(description = "Nome de usuário", example = "admin")
        @NotBlank String username,
        @Schema(description = "Senha em texto", example = "admin123")
        @NotBlank String senha
) {
}
