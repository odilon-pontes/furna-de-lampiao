package com.furnadelampiao.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;


public record ExpedicaoCreateRequest(
    String codigo,
    String titulo,
    String objetivo,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevistro,
    @PositiveOrZero 
    BigDecimal orcamentoAprovado,
    @Positive 
    Integer qtdMaxParticipantes,
    Long cavernaId,
    List<Long> setoresIds
) {}