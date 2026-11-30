package com.furnadelampiao.mapper;


import org.springframework.stereotype.Component;

import com.furnadelampiao.dto.expedicao.CavernaDetalhe;
import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoDetalheResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoUpdateRequest;
import com.furnadelampiao.dto.expedicao.SetorDetalhe;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Setor;


@Component 
public class ExpedicaoMapper {

    public Expedicao toEntity(ExpedicaoCreateRequest request) {
        if (request == null) return null;

        if (request.inicioPrevisto().isAfter(request.terminoPrevisto())) return null;

        return Expedicao.builder()
                .codigo(request.codigo())
                .titulo(request.titulo())
                .objetivo(request.objetivo())
                .inicioPrevisto(request.inicioPrevisto())
                .terminoPrevisto(request.terminoPrevisto())
                .orcamentoAprovado(request.orcamentoAprovado())
                .qtdMaxParticipantes(request.qtdMaxParticipantes())
                .caverna(Caverna.builder()
                            .id(request.cavernaId())
                            .build())
                .setoresVisitados(
                    request.setoresIds().stream().map(
                        (setorId) -> Setor.builder()
                                        .id(setorId)
                                        .build()
                    ).toList()
                )
                .build();
    }

    public ExpedicaoDetalheResponse toDetalheResponse(Expedicao expedicao) {
        if (expedicao == null) return null;

        return new ExpedicaoDetalheResponse(
            expedicao.getTitulo(),
            expedicao.getObjetivo(),
            expedicao.getInicioPrevisto(),
            expedicao.getTerminoPrevisto(),
            expedicao.getOrcamentoAprovado(),
            expedicao.getQtdMaxParticipantes(),
            new CavernaDetalhe(
                expedicao.getCaverna().getNomeOficial(),
                expedicao.getCaverna().getMunicipio(),
                expedicao.getCaverna().getUf()
            ),
            expedicao.getSetoresVisitados().stream().map(
                (setor) -> new SetorDetalhe(
                                setor.getDenominacao(),
                                setor.getDescricao(),
                                setor.getNivelEstimadoDificuldade()
                )
            ).toList()
        );
    }

    public ExpedicaoResumoResponse toResumoResponse(Expedicao expedicao) {
        if (expedicao == null) return null;

        return new ExpedicaoResumoResponse(
            expedicao.getCodigo(),
            expedicao.getTitulo(),
            expedicao.getObjetivo(),
            expedicao.getInicioPrevisto(),
            expedicao.getTerminoPrevisto(),
            expedicao.getOrcamentoAprovado()
        );
    }

    public void toUpdateEntity(ExpedicaoUpdateRequest request, Expedicao expedicao) {
        if (request == null || expedicao == null) return;

        if (request.inicioPrevisto().isAfter(request.terminoPrevisto())) return;

        expedicao.setCodigo(request.codigo());
        expedicao.setTitulo(request.titulo());
        expedicao.setObjetivo(request.objetivo());
        expedicao.setInicioPrevisto(request.inicioPrevisto());
        expedicao.setTerminoPrevisto(request.terminoPrevisto());
        expedicao.setOrcamentoAprovado(request.orcamentoAprovado());
        expedicao.setQtdMaxParticipantes(request.qtdMaxParticipantes());

        if (!request.setoresIds().isEmpty()) {
            expedicao.setSetoresVisitados(
                request.setoresIds().stream().map(
                    setorId -> Setor.builder()
                        .id(setorId)
                        .build()
                ).toList()
            );
        }
    }
}