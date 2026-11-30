package com.furnadelampiao.dto.expedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ExpedicaoUpdateRequest(
    Long id,
    String codigo,
    String titulo,
    String objetivo,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevisto,
    @PositiveOrZero 
    BigDecimal orcamentoAprovado,
    @Positive 
    Integer qtdMaxParticipantes,
    List<Long> setoresIds
) {}
