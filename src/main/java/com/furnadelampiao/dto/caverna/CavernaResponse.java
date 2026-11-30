package com.furnadelampiao.dto.caverna;

import com.furnadelampiao.model.enums.UnidadeFederativa;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaResponse(
        Long id,
        String nomeOficial,
        String codCadastroAmbiental,
        String municipio,
        UnidadeFederativa uf,
        LocalizacaoResponse coordenadas,
        BigDecimal altitude,
        BigDecimal extensao,
        LocalDate dataUltimaInspecao,
        Boolean acessoAtualmentePermitido) {
}
