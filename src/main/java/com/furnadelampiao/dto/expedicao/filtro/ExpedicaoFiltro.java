package com.furnadelampiao.dto.expedicao.filtro;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.furnadelampiao.model.enums.SituacaoExpedicao;


public record ExpedicaoFiltro(
    SituacaoExpedicao situacao,
    LocalDateTime inicio,
    LocalDateTime termino,
    CavernaCampos caverna,
    BigDecimal orcamentoMinimo,
    BigDecimal orcamentoMaximo,
    List<Long> participacoes,
    List<Long> setores
) {}
