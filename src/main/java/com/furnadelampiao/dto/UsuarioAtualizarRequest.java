package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

@Schema(description = "Dados alteráveis de um usuário")
public record UsuarioAtualizarRequest(
        @Schema(description = "Novos perfis do usuário (substituem os atuais)", example = "[\"PESQUISADOR\"]")
        @NotEmpty Set<@NotNull Perfil> perfis,
        @Schema(description = "Usuário ativo? Usuários inativos não conseguem fazer login", example = "true")
        @NotNull Boolean ativo
) {
}
