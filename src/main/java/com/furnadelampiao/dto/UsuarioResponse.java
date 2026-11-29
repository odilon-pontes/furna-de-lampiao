package com.furnadelampiao.dto;

import com.furnadelampiao.security.Perfil;

import java.util.Set;

public record UsuarioResponse(
                Long id,
                String username,
                Boolean ativo,
                Set<Perfil> perfis) {
}
