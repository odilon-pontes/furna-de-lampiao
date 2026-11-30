package com.furnadelampiao.dto.caverna;

import com.furnadelampiao.model.enums.UnidadeFederativa;

public record CavernaResumoResponse(
        Long id,
        String nomeOficial,
        String codCadastroAmbiental,
        String municipio,
        UnidadeFederativa uf,
        Boolean acessoAtualmentePermitido) {
}
