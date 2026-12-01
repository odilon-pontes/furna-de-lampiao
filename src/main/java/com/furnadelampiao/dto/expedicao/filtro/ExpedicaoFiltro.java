package com.furnadelampiao.dto.expedicao.filtro;

import com.furnadelampiao.model.enums.SituacaoExpedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExpedicaoFiltro(
                SituacaoExpedicao situacao,
                LocalDateTime inicio,
                LocalDateTime termino,
                CavernaCampos caverna,
                BigDecimal orcamentoMinimo,
                BigDecimal orcamentoMaximo,
                ParticipanteCampos participante,
                SetorCampos setor) {
}
