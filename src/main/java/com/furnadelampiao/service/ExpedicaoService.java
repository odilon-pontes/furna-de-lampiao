package com.furnadelampiao.service;

import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoUpdateRequest;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.mapper.ExpedicaoMapper;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.PlanoSeguranca;
import com.furnadelampiao.repository.ExpedicaoRepository;
import com.furnadelampiao.repository.PlanoSegurancaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpedicaoService {

    private final ExpedicaoRepository expedicaoRepository;
    private final ExpedicaoMapper expedicaoMapper;
    private final PlanoSegurancaRepository planoSegurancaRepository;

    public ExpedicaoService(ExpedicaoRepository expedicaoRepository,
            ExpedicaoMapper expedicaoMapper,
            PlanoSegurancaRepository planoSegurancaRepository) {
        this.expedicaoRepository = expedicaoRepository;
        this.expedicaoMapper = expedicaoMapper;
        this.planoSegurancaRepository = planoSegurancaRepository;
    }

    @Transactional
    public ExpedicaoResponse criar(ExpedicaoCreateRequest request) {
        Expedicao expedicao = expedicaoMapper.toEntity(request);
        PlanoSeguranca plano = planoSegurancaRepository.save(expedicao.getPlanoSeguranca());
        expedicao.setPlanoSeguranca(plano);
        return expedicaoMapper.toResponse(expedicaoRepository.save(expedicao));
    }

    @Transactional(readOnly = true)
    public List<ExpedicaoResponse> listar() {
        return expedicaoRepository.findAll().stream()
                .map(expedicaoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpedicaoResponse buscarPorId(Long id) {
        return expedicaoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public ExpedicaoResponse atualizar(Long id, ExpedicaoUpdateRequest request) {
        Expedicao expedicao = buscarEntidade(id);
        expedicaoMapper.toUpdateEntity(request, expedicao);
        expedicaoMapper.atualizarPlanoSeguranca(request.planoSeguranca(), expedicao.getPlanoSeguranca());
        return expedicaoMapper.toResponse(expedicaoRepository.save(expedicao));
    }

    @Transactional
    public void remover(Long id) {
        Expedicao expedicao = buscarEntidade(id);
        PlanoSeguranca plano = planoSegurancaRepository.findByExpedicao_Id(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano de segurança não encontrado para a expedição: " + id));

        expedicao.setPlanoSeguranca(null);

        planoSegurancaRepository.delete(plano);
        planoSegurancaRepository.flush();
        expedicaoRepository.delete(expedicao);
        expedicaoRepository.flush();
    }

    private Expedicao buscarEntidade(Long id) {
        return expedicaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Expedição não encontrada: " + id));
    }
}
