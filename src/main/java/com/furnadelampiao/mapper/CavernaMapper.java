package com.furnadelampiao.mapper;

import com.furnadelampiao.dto.caverna.CavernaCreateRequest;
import com.furnadelampiao.dto.caverna.CavernaResponse;
import com.furnadelampiao.dto.caverna.CavernaResumoResponse;
import com.furnadelampiao.dto.caverna.CavernaUpdateRequest;
import com.furnadelampiao.dto.caverna.LocalizacaoRequest;
import com.furnadelampiao.dto.caverna.LocalizacaoResponse;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Localizacao;
import org.springframework.stereotype.Component;

@Component
public class CavernaMapper {

    public Caverna toEntity(CavernaCreateRequest request) {
        if (request == null) {
            return null;
        }

        return Caverna.builder()
                .nomeOficial(request.nomeOficial())
                .codCadastroAmbiental(request.codCadastroAmbiental())
                .municipio(request.municipio())
                .uf(request.uf())
                .coordenadas(toLocalizacao(request.coordenadas()))
                .altitude(request.altitude())
                .extensao(request.extensao())
                .dataUltimaInspecao(request.dataUltimaInspecao())
                .acessoAtualmentePermitido(
                        request.acessoAtualmentePermitido() != null
                                ? request.acessoAtualmentePermitido()
                                : Boolean.FALSE
                )
                .build();
    }

    public void updateEntity(CavernaUpdateRequest request, Caverna caverna) {
        if (request == null || caverna == null) {
            return;
        }

        caverna.setNomeOficial(request.nomeOficial());
        caverna.setCodCadastroAmbiental(request.codCadastroAmbiental());
        caverna.setMunicipio(request.municipio());
        caverna.setUf(request.uf());
        caverna.setCoordenadas(toLocalizacao(request.coordenadas()));
        caverna.setAltitude(request.altitude());
        caverna.setExtensao(request.extensao());
        caverna.setDataUltimaInspecao(request.dataUltimaInspecao());
        if (request.acessoAtualmentePermitido() != null) {
            caverna.setAcessoAtualmentePermitido(request.acessoAtualmentePermitido());
        }
    }

    public CavernaResponse toResponse(Caverna caverna) {
        if (caverna == null) {
            return null;
        }

        return new CavernaResponse(
                caverna.getId(),
                caverna.getNomeOficial(),
                caverna.getCodCadastroAmbiental(),
                caverna.getMunicipio(),
                caverna.getUf(),
                toLocalizacaoResponse(caverna.getCoordenadas()),
                caverna.getAltitude(),
                caverna.getExtensao(),
                caverna.getDataUltimaInspecao(),
                caverna.getAcessoAtualmentePermitido()
        );
    }

    public CavernaResumoResponse toResumoResponse(Caverna caverna) {
        if (caverna == null) {
            return null;
        }

        return new CavernaResumoResponse(
                caverna.getId(),
                caverna.getNomeOficial(),
                caverna.getCodCadastroAmbiental(),
                caverna.getMunicipio(),
                caverna.getUf(),
                caverna.getAcessoAtualmentePermitido()
        );
    }

    private Localizacao toLocalizacao(LocalizacaoRequest request) {
        if (request == null) {
            return null;
        }
        return Localizacao.builder()
                .latitude(request.latitude())
                .longitude(request.longitude())
                .datumGeodesico(request.datumGeodesico())
                .build();
    }

    private LocalizacaoResponse toLocalizacaoResponse(Localizacao localizacao) {
        if (localizacao == null) {
            return null;
        }

        return new LocalizacaoResponse(
                localizacao.getLatitude(),
                localizacao.getLongitude(),
                localizacao.getDatumGeodesico()
        );
    }
}