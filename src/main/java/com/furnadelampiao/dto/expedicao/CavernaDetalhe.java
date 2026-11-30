package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.model.enums.UnidadeFederativa;

public record CavernaDetalhe(
    String nomeOficial,
    String municipio,
    UnidadeFederativa uf
) {}
