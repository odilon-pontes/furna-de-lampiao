package com.furnadelampiao.dto.caverna;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CavernaUpdateRequest(

        @NotBlank
        @Size(max = 50)
        String nomeOficial,

        @NotBlank
        @Size(max = 30)
        String codCadastroAmbiental,

        @NotBlank
        @Size(max = 50)
        String municipio,

        @NotNull
        UnidadeFederativa uf,

        @NotNull
        @Valid
        LocalizacaoRequest coordenadas,


        @Positive
        @Digits(integer = 5, fraction = 2)
        BigDecimal altitude,


        @Positive
        @Digits(integer = 8, fraction = 2)
        BigDecimal extensao,

        @PastOrPresent
        LocalDate dataUltimaInspecao,

        @NotNull
        Boolean acessoAtualmentePermitido) {
}
