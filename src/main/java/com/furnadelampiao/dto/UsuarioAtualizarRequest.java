package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UsuarioAtualizarRequest(
                @NotEmpty Set<@NotNull Perfil> perfis,
                @NotNull Boolean ativo) {
}
