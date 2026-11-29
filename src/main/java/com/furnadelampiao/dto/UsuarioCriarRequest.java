package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioCriarRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.") String senha,
        @NotEmpty Set<@NotNull Perfil> perfis,
        Boolean ativo) {
    @Override
    public String toString() {
        return "UsuarioCriarRequest[username=" + username + ", perfis=" + perfis + ", ativo=" + ativo + "]";
    }
}
