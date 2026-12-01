package com.furnadelampiao.service;

import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoUpdateRequest;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.mapper.ExpedicaoMapper;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.PlanoSeguranca;
import com.furnadelampiao.model.Setor;
import com.furnadelampiao.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class ExpedicaoService {

    private final ExpedicaoRepository expedicaoRepository;
    private final ExpedicaoMapper expedicaoMapper;
    private final PlanoSegurancaRepository planoSegurancaRepository;
    private final CavernaRepository cavernaRepository;
    private final SetorRepository setorRepository;
    private final ParticipacaoRepository participacaoRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final ColetaCientificaRepository coletaRepository;
    private final RelatorioRepository relatorioRepository;
    private final AutorizacaoAmbientalRepository autorizacaoRepository;

    public ExpedicaoService(ExpedicaoRepository expedicaoRepository, ExpedicaoMapper expedicaoMapper,
            PlanoSegurancaRepository planoSegurancaRepository, CavernaRepository cavernaRepository,
            SetorRepository setorRepository, ParticipacaoRepository participacaoRepository,
            MovimentacaoRepository movimentacaoRepository, ColetaCientificaRepository coletaRepository,
            RelatorioRepository relatorioRepository, AutorizacaoAmbientalRepository autorizacaoRepository) {
        this.expedicaoRepository = expedicaoRepository;
        this.expedicaoMapper = expedicaoMapper;
        this.planoSegurancaRepository = planoSegurancaRepository;
        this.cavernaRepository = cavernaRepository;
        this.setorRepository = setorRepository;
        this.participacaoRepository = participacaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.coletaRepository = coletaRepository;
        this.relatorioRepository = relatorioRepository;
        this.autorizacaoRepository = autorizacaoRepository;
    }

    @Transactional
    public ExpedicaoResponse criar(ExpedicaoCreateRequest request) {
        if (expedicaoRepository.existsByCodigo(request.codigo())) {
            throw new ConflitoNegocioException("Já existe uma expedição com o código '" + request.codigo() + "'.");
        }
        Caverna caverna = buscarCaverna(request.cavernaId());
        List<Setor> setores = carregarSetores(request.setoresIds(), caverna);
        validarPeriodo(request.inicioPrevisto(), request.terminoPrevisto());
        Expedicao expedicao = expedicaoMapper.toEntity(request, caverna, setores);
        PlanoSeguranca plano = planoSegurancaRepository.save(expedicao.getPlanoSeguranca());
        expedicao.setPlanoSeguranca(plano);
        return expedicaoMapper.toResponse(expedicaoRepository.save(expedicao));
    }

    @Transactional(readOnly = true)
    public List<ExpedicaoResponse> listar() {
        return expedicaoRepository.findAll().stream().map(expedicaoMapper::toResponse).toList();
    }

    @Transactional (readOnly = true)
    public Page<ExpedicaoResumoResponse> listarComFiltro(ExpedicaoFiltro filtro, Pageable pageable) {
        return expedicaoRepository.buscaExpedicaoFiltro(filtro, pageable);
    }

    @Transactional(readOnly = true)
    public ExpedicaoResponse buscarPorId(Long id) {
        return expedicaoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public ExpedicaoResponse atualizar(Long id, ExpedicaoUpdateRequest request) {
        Expedicao expedicao = buscarEntidade(id);
        if (expedicaoRepository.existsByCodigoAndIdNot(request.codigo(), id)) {
            throw new ConflitoNegocioException("Já existe uma expedição com o código '" + request.codigo() + "'.");
        }
        Caverna caverna = buscarCaverna(request.cavernaId());
        List<Setor> setores = carregarSetores(request.setoresIds(), caverna);
        validarPeriodo(request.inicioPrevisto(), request.terminoPrevisto());
        expedicaoMapper.toUpdateEntity(request, expedicao, caverna, setores);
        expedicaoMapper.atualizarPlanoSeguranca(request.planoSeguranca(), expedicao.getPlanoSeguranca());
        return expedicaoMapper.toResponse(expedicaoRepository.save(expedicao));
    }

    @Transactional
    public void remover(Long id) {
        Expedicao expedicao = buscarEntidade(id);
        verificarDependencias(id);
        PlanoSeguranca plano = planoSegurancaRepository.findByExpedicao_Id(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano de segurança não encontrado para a expedição: " + id));
        expedicaoRepository.delete(expedicao);
        expedicaoRepository.flush();
        planoSegurancaRepository.delete(plano);
    }

    private void verificarDependencias(Long id) {
        if (participacaoRepository.existsByExpedicaoId(id)) conflitoDependencia("participações");
        if (movimentacaoRepository.existsByExpedicaoId(id)) conflitoDependencia("movimentações");
        if (coletaRepository.existsByExpedicaoId(id)) conflitoDependencia("coletas científicas");
        if (relatorioRepository.existsByExpedicaoId(id)) conflitoDependencia("relatório");
        if (autorizacaoRepository.existsByExpedicaoId(id)) conflitoDependencia("autorizações ambientais");
    }

    private static void conflitoDependencia(String dependencia) {
        throw new ConflitoNegocioException("Não é possível excluir a expedição: há " + dependencia + " vinculada.");
    }

    private Caverna buscarCaverna(Long id) {
        return cavernaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caverna não encontrada: " + id));
    }

    private List<Setor> carregarSetores(List<Long> ids, Caverna caverna) {
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new RegraNegocioException("A lista de setores não pode conter IDs duplicados.");
        }
        List<Setor> setores = new ArrayList<>();
        for (Long id : ids) {
            Setor setor = setorRepository.findById(id)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado: " + id));
            if (!setor.getCaverna().getId().equals(caverna.getId())) {
                throw new RegraNegocioException("O setor " + id + " não pertence à caverna " + caverna.getId() + ".");
            }
            setores.add(setor);
        }
        return setores;
    }

    private static void validarPeriodo(java.time.LocalDateTime inicio, java.time.LocalDateTime termino) {
        if (!termino.isAfter(inicio)) {
            throw new RegraNegocioException("O término previsto deve ser posterior ao início previsto.");
        }
    }

    private Expedicao buscarEntidade(Long id) {
        return expedicaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Expedição não encontrada: " + id));
    }
}
