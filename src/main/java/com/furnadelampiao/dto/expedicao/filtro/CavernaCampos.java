package com.furnadelampiao.dto.expedicao.filtro;

import com.furnadelampiao.model.enums.UnidadeFederativa;

public record CavernaCampos(
    Long id,
    String nome,
    UnidadeFederativa uf
) {}
