package com.furnadelampiao.dto.expedicao;

import com.furnadelampiao.dto.caverna.LocalizacaoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PlanoSegurancaRequest(
        @NotEmpty(message = "Informe ao menos um procedimento de evacuação")
        @Size(max = 100, message = "O plano não pode possuir mais de 100 procedimentos")
        List<@NotBlank @Size(max = 500) String> procedimentosEvacuacao,

        @NotNull(message = "O ponto externo de encontro é obrigatório")
        @Valid
        LocalizacaoRequest pontoExternoEncontro,

        @NotNull(message = "O tempo máximo sem comunicação é obrigatório")
        @Positive(message = "O tempo máximo sem comunicação deve ser maior que zero")
        Integer tempoMaxSemComunicacao,

        @NotBlank(message = "O telefone de emergência é obrigatório")
        @Size(max = 20, message = "O telefone de emergência deve ter no máximo 20 caracteres")
        String telefoneEmergencia,

        @NotNull(message = "Informe se a equipe médica é necessária")
        Boolean necessidadeEquipeMedica
) {
}
