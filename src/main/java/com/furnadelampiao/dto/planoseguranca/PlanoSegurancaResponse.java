package com.furnadelampiao.dto.planoseguranca;

import com.furnadelampiao.dto.caverna.LocalizacaoResponse;

import java.util.List;

/** {@code mapaRota} traz so os metadados (null se nenhum arquivo foi enviado); o binario vem do endpoint de download. */
public record PlanoSegurancaResponse(
        Long id,
        List<String> procedimentosEvacuacao,
        LocalizacaoResponse pontoExternoEncontro,
        Integer tempoMaxSemComunicacao,
        String telefoneEmergencia,
        Boolean necessidadeEquipeMedica,
        MapaRotaResponse mapaRota) {
}
