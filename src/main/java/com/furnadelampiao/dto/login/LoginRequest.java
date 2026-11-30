package com.furnadelampiao.dto.login;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String username,
        @NotBlank String senha
) {
}
