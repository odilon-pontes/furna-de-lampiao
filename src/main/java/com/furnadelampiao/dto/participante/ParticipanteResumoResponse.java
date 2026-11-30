package com.furnadelampiao.dto.participante;

import com.furnadelampiao.model.enums.PapelParticipante;

import java.time.LocalDate;

public record ParticipanteResumoResponse(
        Long pessoaId,
        String nome,
        PapelParticipante papel,
        LocalDate dataConfirmacao,
        Boolean presencaConfirmada
) {
}