package com.furnadelampiao.mapper;

import com.furnadelampiao.dto.UsuarioResponse;
import com.furnadelampiao.security.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);
}
