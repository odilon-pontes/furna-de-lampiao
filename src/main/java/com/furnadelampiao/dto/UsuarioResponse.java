package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "Dados públicos do usuário (nunca inclui a senha)")
public record UsuarioResponse(
        @Schema(description = "Identificador", example = "1")
        Long id,
        @Schema(description = "Nome de usuário", example = "maria.silva")
        String username,
        @Schema(description = "Usuário ativo?", example = "true")
        Boolean ativo,
        @Schema(description = "Perfis do usuário", example = "[\"PESQUISADOR\"]")
        Set<Perfil> perfis
) {
}
