package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.model.enums.SituacaoExpedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExpedicaoResponse(
        Long id,
        String codigo,
        String titulo,
        String objetivo,
        String nomeCaverna,
        LocalDateTime inicioPrevisto,
        LocalDateTime terminoPrevisto,
        BigDecimal orcamentoAprovado,
        BigDecimal custoRealizado,
        Integer qtdMaxParticipantes,
        SituacaoExpedicao situacao,
        Boolean cancelamentoEmergencial,
        CavernaDetalhe caverna,
        List<SetorDetalhe> setoresVisitados,
        PlanoSegurancaResponse planoSeguranca
) {
    public ExpedicaoResponse {
        setoresVisitados = setoresVisitados == null ? List.of() : List.copyOf(setoresVisitados);
    }
}
