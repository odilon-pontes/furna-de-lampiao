package com.furnadelampiao.service;

import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.mapper.ExpedicaoMapper;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.PlanoSeguranca;
import com.furnadelampiao.model.Setor;
import com.furnadelampiao.model.enums.SituacaoExpedicao;
import com.furnadelampiao.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExpedicaoService {

    private final ExpedicaoRepository expedicaoRepository;
    private final PlanoSegurancaRepository planoSegurancaRepository;
    private final CavernaRepository cavernaRepository;
    private final SetorRepository setorRepository;
    private final ParticipacaoRepository participacaoRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final ColetaCientificaRepository coletaCientificaRepository;
    private final AutorizacaoAmbientalRepository autorizacaoAmbientalRepository;
    private final RelatorioRepository relatorioRepository;
    private final ExpedicaoMapper expedicaoMapper;

    public ExpedicaoService(ExpedicaoRepository expedicaoRepository,
                            PlanoSegurancaRepository planoSegurancaRepository,
                            CavernaRepository cavernaRepository,
                            SetorRepository setorRepository,
                            ParticipacaoRepository participacaoRepository,
                            MovimentacaoRepository movimentacaoRepository,
                            ColetaCientificaRepository coletaCientificaRepository,
                            AutorizacaoAmbientalRepository autorizacaoAmbientalRepository,
                            RelatorioRepository relatorioRepository,
                            ExpedicaoMapper expedicaoMapper) {
        this.expedicaoRepository = expedicaoRepository;
        this.planoSegurancaRepository = planoSegurancaRepository;
        this.cavernaRepository = cavernaRepository;
        this.setorRepository = setorRepository;
        this.participacaoRepository = participacaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.coletaCientificaRepository = coletaCientificaRepository;
        this.autorizacaoAmbientalRepository = autorizacaoAmbientalRepository;
        this.relatorioRepository = relatorioRepository;
        this.expedicaoMapper = expedicaoMapper;
    }

    @Transactional
    public ExpedicaoResponse criar(ExpedicaoCreateRequest request) {
        if (!request.terminoPrevisto().isAfter(request.inicioPrevisto())) {
            throw new RegraNegocioException("A data de término deve ser posterior à data de início.");
        }
        if (expedicaoRepository.existsByCodigo(request.codigo())) {
            throw new ConflitoNegocioException(
                    "Já existe uma expedição com o código '" + request.codigo() + "'.");
        }
        Caverna caverna = cavernaRepository.findById(request.cavernaId())
                .orElseThrow(() -> new RegraNegocioException(
                        "A caverna informada não existe: " + request.cavernaId()));
        List<Setor> setores = resolverSetores(request.setoresIds(), caverna);

        Expedicao expedicao = expedicaoMapper.toEntity(request);
        expedicao.setCaverna(caverna);
        expedicao.setSetoresVisitados(new ArrayList<>(setores));
        expedicao.setSituacao(SituacaoExpedicao.PLANEJADA);

        // Sem cascade: o plano precisa estar persistido antes da expedicao (FK NOT NULL).
        expedicao.setPlanoSeguranca(planoSegurancaRepository.save(expedicao.getPlanoSeguranca()));
        return expedicaoMapper.toResponse(expedicaoRepository.save(expedicao));
    }

    @Transactional
    public void remover(Long id) {
        Expedicao expedicao = expedicaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Expedição não encontrada: " + id));

        List<String> vinculos = vinculos(id);
        if (!vinculos.isEmpty()) {
            throw new ConflitoNegocioException("Não é possível excluir a expedição '" + expedicao.getCodigo()
                    + "': existem registros vinculados (" + String.join(", ", vinculos) + ").");
        }

        PlanoSeguranca plano = expedicao.getPlanoSeguranca();
        Long planoId = plano == null ? null : plano.getId();

        expedicaoRepository.delete(expedicao);
        expedicaoRepository.flush();
        if (planoId != null) {
            planoSegurancaRepository.deleteById(planoId);
        }
    }

    private List<Setor> resolverSetores(List<Long> idsInformados, Caverna caverna) {
        Map<Long, Setor> daCaverna = setorRepository.findByCavernaId(caverna.getId()).stream()
                .collect(Collectors.toMap(Setor::getId, Function.identity()));
        List<Long> ids = idsInformados.stream().distinct().toList();
        List<Long> invalidos = ids.stream().filter(id -> !daCaverna.containsKey(id)).toList();
        if (!invalidos.isEmpty()) {
            throw new RegraNegocioException("Os setores " + invalidos + " não existem ou não pertencem à caverna '"
                    + caverna.getNomeOficial() + "'.");
        }
        return ids.stream().map(daCaverna::get).toList();
    }

    private List<String> vinculos(Long expedicaoId) {
        List<String> vinculos = new ArrayList<>();
        if (participacaoRepository.existsByExpedicaoId(expedicaoId)) {
            vinculos.add("participações");
        }
        if (movimentacaoRepository.existsByExpedicaoId(expedicaoId)) {
            vinculos.add("movimentações de equipamentos");
        }
        if (coletaCientificaRepository.existsByExpedicaoId(expedicaoId)) {
            vinculos.add("coletas científicas");
        }
        if (autorizacaoAmbientalRepository.existsByExpedicaoId(expedicaoId)) {
            vinculos.add("autorizações ambientais");
        }
        if (relatorioRepository.existsByExpedicaoId(expedicaoId)) {
            vinculos.add("relatório final");
        }
        return vinculos;
    }
}
