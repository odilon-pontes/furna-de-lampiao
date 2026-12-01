
package com.furnadelampiao.mapper;

import java.util.ArrayList;
import java.util.List;

import com.furnadelampiao.dto.expedicao.*;
import org.springframework.stereotype.Component;

import com.furnadelampiao.dto.caverna.LocalizacaoResponse;
import com.furnadelampiao.dto.planoseguranca.MapaRotaResponse;
import com.furnadelampiao.dto.planoseguranca.PlanoSegurancaRequest;
import com.furnadelampiao.dto.planoseguranca.PlanoSegurancaResponse;

import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Localizacao;
import com.furnadelampiao.model.PlanoSeguranca;
import com.furnadelampiao.model.Setor;

@Component
public class ExpedicaoMapper {

    public Expedicao toEntity(ExpedicaoCreateRequest request) {

        if (request == null) {
            return null;
        }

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
                        request.setoresIds().stream()
                                .map(id -> Setor.builder()
                                        .id(id)
                                        .build())
                                .toList()
                )
                .planoSeguranca(toPlanoEntity(request.planoSeguranca()))
                .build();
    }

    public ExpedicaoDetalheResponse toDetalheResponse(
            Expedicao expedicao) {

        if (expedicao == null) {
            return null;
        }

        CavernaDetalhe cavernaDetalhe = null;

        if (expedicao.getCaverna() != null) {

            cavernaDetalhe = new CavernaDetalhe(
                    expedicao.getCaverna().getNomeOficial(),
                    expedicao.getCaverna().getMunicipio(),
                    expedicao.getCaverna().getUf()
            );
        }

        List<SetorDetalhe> setoresDetalhe =
                expedicao.getSetoresVisitados() == null
                ? List.of()
                : expedicao.getSetoresVisitados().stream()
                    .map(setor -> new SetorDetalhe(
                            setor.getDenominacao(),
                            setor.getDescricao(),
                            setor.getNivelEstimadoDificuldade()
                    ))
                    .toList();

        return new ExpedicaoDetalheResponse(
                expedicao.getTitulo(),
                expedicao.getObjetivo(),
                expedicao.getInicioPrevisto(),
                expedicao.getTerminoPrevisto(),
                expedicao.getOrcamentoAprovado(),
                expedicao.getQtdMaxParticipantes(),
                cavernaDetalhe,
                setoresDetalhe
        );
    }

    public ExpedicaoResumoResponse toResumoResponse(
            Expedicao expedicao) {

        if (expedicao == null) {
            return null;
        }

        return new ExpedicaoResumoResponse(
                expedicao.getCodigo(),
                expedicao.getTitulo(),
                expedicao.getCaverna() == null
                        ? null
                        : expedicao.getCaverna().getNomeOficial(),
                expedicao.getInicioPrevisto(),
                expedicao.getTerminoPrevisto(),
                expedicao.getSituacao()
        );
    }

    public void toUpdateEntity(
            ExpedicaoUpdateRequest request,
            Expedicao expedicao) {

        if (request == null || expedicao == null) {
            return;
        }

        expedicao.setCodigo(request.codigo());
        expedicao.setTitulo(request.titulo());
        expedicao.setObjetivo(request.objetivo());
        expedicao.setInicioPrevisto(request.inicioPrevisto());
        expedicao.setTerminoPrevisto(request.terminoPrevisto());
        expedicao.setOrcamentoAprovado(request.orcamentoAprovado());
        expedicao.setQtdMaxParticipantes(
                request.qtdMaxParticipantes()
        );

        expedicao.setCaverna(
                Caverna.builder()
                        .id(request.cavernaId())
                        .build()
        );

        List<Setor> setores = request.setoresIds().stream()
                .map(id -> Setor.builder()
                        .id(id)
                        .build())
                .toList();

        expedicao.setSetoresVisitados(setores);
    }

    public PlanoSeguranca toPlanoEntity(PlanoSegurancaRequest request) {

        if (request == null) {
            return null;
        }

        return PlanoSeguranca.builder()
                .procedimentosEvacuacao(new ArrayList<>(request.procedimentosEvacuacao()))
                .pontoExternoEncontro(new Localizacao(
                        request.pontoExternoEncontro().latitude(),
                        request.pontoExternoEncontro().longitude(),
                        request.pontoExternoEncontro().datumGeodesico()))
                .tempoMaxSemComunicacao(request.tempoMaxSemComunicacao())
                .telefoneEmergencia(request.telefoneEmergencia())
                .necessidadeEquipeMedica(Boolean.TRUE.equals(request.necessidadeEquipeMedica()))
                .build();
    }

    public PlanoSegurancaResponse toPlanoResponse(PlanoSeguranca plano) {

        if (plano == null) {
            return null;
        }

        Localizacao ponto = plano.getPontoExternoEncontro();
        MapaRotaResponse mapa = plano.getMapaRotaNomeArquivo() == null
                ? null
                : new MapaRotaResponse(
                        plano.getMapaRotaNomeArquivo(),
                        plano.getMapaRotaContentType(),
                        plano.getMapaRotaTamanhoBytes() == null ? 0L : plano.getMapaRotaTamanhoBytes());

        return new PlanoSegurancaResponse(
                plano.getId(),
                plano.getProcedimentosEvacuacao() == null
                        ? List.of()
                        : List.copyOf(plano.getProcedimentosEvacuacao()),
                ponto == null
                        ? null
                        : new LocalizacaoResponse(ponto.getLatitude(), ponto.getLongitude(), ponto.getDatumGeodesico()),
                plano.getTempoMaxSemComunicacao(),
                plano.getTelefoneEmergencia(),
                plano.getNecessidadeEquipeMedica(),
                mapa);
    }

    public ExpedicaoResponse toResponse(Expedicao expedicao) {

        if (expedicao == null) {
            return null;
        }

        return new ExpedicaoResponse(
                expedicao.getId(),
                expedicao.getCodigo(),
                expedicao.getTitulo(),
                expedicao.getObjetivo(),
                expedicao.getCaverna() == null ? null : expedicao.getCaverna().getNomeOficial(),
                expedicao.getInicioPrevisto(),
                expedicao.getTerminoPrevisto(),
                expedicao.getOrcamentoAprovado(),
                expedicao.getCustoRealizado(),
                expedicao.getQtdMaxParticipantes(),
                expedicao.getSituacao(),
                expedicao.getCancelamentoEmergencial(),
                List.of(),
                toPlanoResponse(expedicao.getPlanoSeguranca()));
    }
}
