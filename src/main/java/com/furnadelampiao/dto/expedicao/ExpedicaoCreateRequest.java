
package com.furnadelampiao.dto.expedicao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.furnadelampiao.dto.planoseguranca.PlanoSegurancaRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ExpedicaoCreateRequest(

    @NotBlank(message = "O código é obrigatório")
    @Size(max = 30, message = "O código deve ter no máximo 30 caracteres")
    String codigo,

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 50, message = "O título deve ter no máximo 50 caracteres")
    String titulo,

    @NotBlank(message = "O objetivo é obrigatório")
    @Size(max = 500, message = "O objetivo deve ter no máximo 500 caracteres")
    String objetivo,

    @NotNull(message = "A data de início é obrigatória")
    LocalDateTime inicioPrevisto,

    @NotNull(message = "A data de término é obrigatória")
    LocalDateTime terminoPrevisto,

    @NotNull(message = "O orçamento é obrigatório")
    @PositiveOrZero(message = "O orçamento não pode ser negativo")
    BigDecimal orcamentoAprovado,

    @NotNull(message = "A quantidade máxima é obrigatória")
    @Positive(message = "A quantidade máxima deve ser maior que zero")
    Integer qtdMaxParticipantes,

    @NotNull(message = "A caverna é obrigatória")
    @Positive(message = "O ID da caverna deve ser positivo")
    Long cavernaId,

    @NotNull(message = "A lista de setores não pode ser nula")
    @Size(max = 100, message = "A expedição não pode possuir mais de 100 setores")
    List<@NotNull @Positive Long> setoresIds,

    /** Criado na mesma transacao da expedicao (sem cascade no mapeamento). */
    @NotNull(message = "O plano de segurança é obrigatório")
    @Valid
    PlanoSegurancaRequest planoSeguranca

) {}
