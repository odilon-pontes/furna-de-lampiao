package com.furnadelampiao.dto.expedicao.filtro;

import com.furnadelampiao.model.enums.SituacaoExpedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Filtros da busca de expedições. Todos são opcionais e combinados com AND.
 *
 * <p>Período: retorna as expedições que têm qualquer sobreposição com o intervalo
 * [inicio, termino], incluindo os limites. Cada extremo funciona sozinho.
 */
public record ExpedicaoFiltro(
        SituacaoExpedicao situacao,
        LocalDateTime inicio,
        LocalDateTime termino,
        CavernaCampos caverna,
        BigDecimal orcamentoMinimo,
        BigDecimal orcamentoMaximo,
        ParticipanteCampos participante,
        SetorCampos setor
) {
}
