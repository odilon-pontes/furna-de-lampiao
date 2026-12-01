package com.furnadelampiao.service;

import com.furnadelampiao.dto.PaginaResponse;
import com.furnadelampiao.dto.caverna.CavernaCreateRequest;
import com.furnadelampiao.dto.caverna.CavernaResponse;
import com.furnadelampiao.dto.caverna.CavernaResumoResponse;
import com.furnadelampiao.dto.caverna.CavernaUpdateRequest;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.mapper.CavernaMapper;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import com.furnadelampiao.repository.CavernaRepository;
import com.furnadelampiao.repository.ExpedicaoRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class CavernaService {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
            "id", "nomeOficial", "codCadastroAmbiental", "municipio", "uf",
            "altitude", "extensao", "dataUltimaInspecao", "acessoAtualmentePermitido");

    private final CavernaRepository cavernaRepository;
    private final ExpedicaoRepository expedicaoRepository;
    private final CavernaMapper cavernaMapper;

    public CavernaService(CavernaRepository cavernaRepository,
            ExpedicaoRepository expedicaoRepository,
            CavernaMapper cavernaMapper) {
        this.cavernaRepository = cavernaRepository;
        this.expedicaoRepository = expedicaoRepository;
        this.cavernaMapper = cavernaMapper;
    }

    @Transactional
    public CavernaResponse criar(CavernaCreateRequest request) {
        if (cavernaRepository.existsByCodCadastroAmbiental(request.codCadastroAmbiental())) {
            throw conflitoCodigo(request.codCadastroAmbiental());
        }
        Caverna salva = cavernaRepository.save(cavernaMapper.toEntity(request));
        return cavernaMapper.toResponse(salva);
    }

    @Transactional(readOnly = true)
    public CavernaResponse buscarPorId(Long id) {
        return cavernaMapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<CavernaResumoResponse> listar(UnidadeFederativa uf, String municipio, Pageable pageable) {
        validarOrdenacao(pageable.getSort());
        return PaginaResponse.of(
                cavernaRepository.findAll(filtro(uf, municipio), pageable)
                        .map(cavernaMapper::toResumoResponse));
    }

    @Transactional
    public CavernaResponse atualizar(Long id, CavernaUpdateRequest request) {
        Caverna caverna = buscarEntidade(id);
        if (cavernaRepository.existsByCodCadastroAmbientalAndIdNot(request.codCadastroAmbiental(), id)) {
            throw conflitoCodigo(request.codCadastroAmbiental());
        }
        cavernaMapper.updateEntity(request, caverna);
        return cavernaMapper.toResponse(cavernaRepository.saveAndFlush(caverna));
    }

    @Transactional
    public void remover(Long id) {
        Caverna caverna = buscarEntidade(id);
        long expedicoes = expedicaoRepository.countByCavernaId(id);
        if (expedicoes > 0) {
            throw new ConflitoNegocioException(
                    "Não é possível excluir a caverna '" + caverna.getNomeOficial()
                            + "': ela possui " + expedicoes + " expedição(ões) vinculada(s).");
        }
        cavernaRepository.delete(caverna);
    }

    private Caverna buscarEntidade(Long id) {
        return cavernaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caverna não encontrada: " + id));
    }

    private static ConflitoNegocioException conflitoCodigo(String codigo) {
        return new ConflitoNegocioException(
                "Já existe uma caverna com o código de cadastro ambiental '" + codigo + "'.");
    }

    private static void validarOrdenacao(Sort sort) {
        for (Sort.Order ordem : sort) {
            if (!CAMPOS_ORDENAVEIS.contains(ordem.getProperty())) {
                throw new RegraNegocioException("Campo de ordenação inválido: '" + ordem.getProperty()
                        + "'. Permitidos: " + new java.util.TreeSet<>(CAMPOS_ORDENAVEIS) + ".");
            }
        }
    }

    private static Specification<Caverna> filtro(UnidadeFederativa uf, String municipio) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            if (uf != null) {
                predicados.add(cb.equal(root.get("uf"), uf));
            }
            if (StringUtils.hasText(municipio)) {
                String padrao = "%" + escaparLike(municipio.trim().toLowerCase()) + "%";
                predicados.add(cb.like(cb.lower(root.<String>get("municipio")), padrao, '\\'));
            }
            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }

    private static String escaparLike(String valor) {
        return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
