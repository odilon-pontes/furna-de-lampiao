package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.model.enums.SituacaoExpedicao;

import java.time.LocalDateTime;

public record ExpedicaoResumoResponse(
        String codigo,
        String titulo,
        String nomeCaverna,
        LocalDateTime inicioPrevisto,
        LocalDateTime terminoPrevisto,
        SituacaoExpedicao situacao
) {
}
