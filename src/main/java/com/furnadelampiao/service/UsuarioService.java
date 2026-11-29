package com.furnadelampiao.service;

import com.furnadelampiao.dto.UsuarioAtualizarRequest;
import com.furnadelampiao.dto.UsuarioCriarRequest;
import com.furnadelampiao.dto.UsuarioResponse;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.mapper.UsuarioMapper;
import com.furnadelampiao.security.Perfil;
import com.furnadelampiao.security.Usuario;
import com.furnadelampiao.security.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional
    public UsuarioResponse criar(UsuarioCriarRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ConflitoNegocioException(
                    "Já existe um usuário com o username '" + request.username() + "'.");
        }
        Usuario usuario = Usuario.builder()
                .username(request.username())
                .senhaHash(passwordEncoder.encode(request.senha()))
                .ativo(request.ativo() != null ? request.ativo() : true)
                .perfis(new HashSet<>(request.perfis()))
                .build();
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return usuarioMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioAtualizarRequest request) {
        Usuario usuario = buscarEntidade(id);

        boolean continuaAdministradorAtivo = request.ativo() && request.perfis().contains(Perfil.ADMINISTRADOR);
        if (ehAdministradorAtivo(usuario) && !continuaAdministradorAtivo) {
            garantirOutroAdministradorAtivo();
        }

        usuario.setAtivo(request.ativo());
        usuario.getPerfis().clear();
        usuario.getPerfis().addAll(request.perfis());
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = buscarEntidade(id);
        if (ehAdministradorAtivo(usuario)) {
            garantirOutroAdministradorAtivo();
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }

    private boolean ehAdministradorAtivo(Usuario usuario) {
        return Boolean.TRUE.equals(usuario.getAtivo())
                && usuario.getPerfis().contains(Perfil.ADMINISTRADOR);
    }

    private void garantirOutroAdministradorAtivo() {
        if (usuarioRepository.contarAtivosPorPerfil(Perfil.ADMINISTRADOR) <= 1) {
            throw new RegraNegocioException(
                    "O sistema precisa manter pelo menos um administrador ativo.");
        }
    }
}
