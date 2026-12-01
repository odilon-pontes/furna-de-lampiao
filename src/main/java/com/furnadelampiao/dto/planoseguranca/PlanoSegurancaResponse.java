package com.furnadelampiao.dto.planoseguranca;

import com.furnadelampiao.dto.caverna.LocalizacaoResponse;

import java.util.List;

public record PlanoSegurancaResponse(
                Long id,
                List<String> procedimentosEvacuacao,
                LocalizacaoResponse pontoExternoEncontro,
                Integer tempoMaxSemComunicacao,
                String telefoneEmergencia,
                Boolean necessidadeEquipeMedica,
                MapaRotaResponse mapaRota) {
}
