package com.furnadelampiao.dto.planoseguranca;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.furnadelampiao.dto.caverna.LocalizacaoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Plano de seguranca aninhado em ExpedicaoCreateRequest.
 * Sem {@code id} (rejeitado com 400) e sem mapa de rota: o arquivo e enviado depois,
 * por PUT /api/planos-seguranca/{id}/mapa-rota.
 */
@JsonIgnoreProperties(ignoreUnknown = false)
public record PlanoSegurancaRequest(

        @NotEmpty(message = "Informe ao menos um procedimento de evacuação")
        @Size(max = 50, message = "O plano não pode ter mais de 50 procedimentos")
        List<@NotBlank(message = "O procedimento não pode ser vazio")
             @Size(max = 500, message = "Cada procedimento deve ter no máximo 500 caracteres") String> procedimentosEvacuacao,

        @NotNull(message = "O ponto externo de encontro é obrigatório")
        @Valid
        LocalizacaoRequest pontoExternoEncontro,

        @NotNull(message = "O tempo máximo sem comunicação é obrigatório")
        @Positive(message = "O tempo máximo sem comunicação deve ser maior que zero")
        Integer tempoMaxSemComunicacao,

        @NotBlank(message = "O telefone de emergência é obrigatório")
        @Size(max = 20, message = "O telefone de emergência deve ter no máximo 20 caracteres")
        String telefoneEmergencia,

        /** Opcional; padrao false. */
        Boolean necessidadeEquipeMedica) {
}
