package com.furnadelampiao.security;

import com.furnadelampiao.repository.Repository;

public interface UsuarioRepository extends Repository<Usuario, Long> {

    Usuario buscarPorUsername(String username);
}
