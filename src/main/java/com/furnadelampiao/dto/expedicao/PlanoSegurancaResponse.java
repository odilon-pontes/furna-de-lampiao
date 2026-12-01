package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.dto.caverna.LocalizacaoResponse;

import java.util.List;

public record PlanoSegurancaResponse(
        Long id,
        List<String> procedimentosEvacuacao,
        LocalizacaoResponse pontoExternoEncontro,
        Integer tempoMaxSemComunicacao,
        String telefoneEmergencia,
        Boolean necessidadeEquipeMedica,
        String mapaRotaNomeArquivo,
        String mapaRotaContentType,
        Long mapaRotaTamanhoBytes
) {
    public PlanoSegurancaResponse {
        procedimentosEvacuacao = procedimentosEvacuacao == null
                ? List.of()
                : List.copyOf(procedimentosEvacuacao);
    }
}
