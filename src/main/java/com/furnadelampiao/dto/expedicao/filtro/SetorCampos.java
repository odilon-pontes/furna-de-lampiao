package com.furnadelampiao.dto.expedicao.filtro;

import com.furnadelampiao.model.enums.NivelDificuldadeSetor;

public record SetorCampos(
                Long id,
                NivelDificuldadeSetor dificuldade) {
}
