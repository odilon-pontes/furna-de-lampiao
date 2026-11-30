package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(description = "Dados para criação de um usuário")
public record UsuarioCriarRequest(
        @Schema(description = "Nome de usuário único (3 a 50 caracteres)", example = "maria.silva")
        @NotBlank @Size(min = 3, max = 50) String username,
        @Schema(description = "Senha (8 a 72 caracteres); armazenada em BCrypt e nunca devolvida", example = "senha1234")
        @NotBlank @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.") String senha,
        @Schema(description = "Perfis do usuário (pelo menos um)", example = "[\"PESQUISADOR\"]")
        @NotEmpty Set<@NotNull Perfil> perfis,
        @Schema(description = "Se omitido, o usuário é criado ativo", example = "true")
        Boolean ativo
) {
    @Override
    public String toString() {
        return "UsuarioCriarRequest[username=" + username + ", perfis=" + perfis + ", ativo=" + ativo + "]";
    }
}
