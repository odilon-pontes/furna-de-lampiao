package com.furnadelampiao.dto.expedicao.filtro;

import com.furnadelampiao.model.enums.NivelDificuldadeSetor;

/** Filtro por setor visitado. Quando os dois campos são informados, valem para o mesmo setor. */
public record SetorCampos(
        Long id,
        NivelDificuldadeSetor dificuldade
) {
}
