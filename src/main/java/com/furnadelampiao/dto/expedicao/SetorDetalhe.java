package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.model.enums.NivelDificuldadeSetor;

public record SetorDetalhe(
    String denominacao,
    String descricao,
    NivelDificuldadeSetor nivelEstimadoDificuldade
) {}
