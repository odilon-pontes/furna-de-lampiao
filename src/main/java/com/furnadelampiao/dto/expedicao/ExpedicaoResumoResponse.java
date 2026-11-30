package com.furnadelampiao.dto.expedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.PositiveOrZero;

public record ExpedicaoResumoResponse(
    String codigo,
    String titulo,
    String objetivo,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevisto,
    @PositiveOrZero 
    BigDecimal orcamentoAprovado
) {}
