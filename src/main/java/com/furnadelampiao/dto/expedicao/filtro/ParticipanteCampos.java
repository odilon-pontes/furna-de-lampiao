package com.furnadelampiao.dto.expedicao.filtro;

/** Filtro pela pessoa participante da expedição. O id é o da Pessoa, não o da Participacao. */
public record ParticipanteCampos(
        Long id,
        String nome
) {
}
