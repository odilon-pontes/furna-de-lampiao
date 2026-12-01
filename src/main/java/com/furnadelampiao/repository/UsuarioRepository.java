package com.furnadelampiao.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.furnadelampiao.model.Usuario;
import com.furnadelampiao.security.Perfil;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    @Override
    @EntityGraph(attributePaths = "perfis")
    List<Usuario> findAll();

    @Query("""
            SELECT COUNT(u) FROM Usuario u JOIN u.perfis p
            WHERE p = :perfil AND u.ativo = true
            """)
    long contarAtivosPorPerfil(@Param("perfil") Perfil perfil);
}
