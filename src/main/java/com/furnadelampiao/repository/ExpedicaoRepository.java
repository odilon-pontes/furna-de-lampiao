package com.furnadelampiao.repository;

import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.enums.SituacaoExpedicao;
import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.repository.expedicao.ExpedicaoRepositoryCustom;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExpedicaoRepository extends JpaRepository<Expedicao, Long>, ExpedicaoRepositoryCustom {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    Optional<Expedicao> findByCodigo(String codigo);

    List<Expedicao> findByCavernaId(Long cavernaId);

    long countByCavernaId(Long cavernaId);

    List<Expedicao> findBySituacao(SituacaoExpedicao situacao);

    @Query("""
            SELECT new com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse(
                e.codigo, e.titulo, e.caverna.nomeOficial,
                e.inicioPrevisto, e.terminoPrevisto, e.situacao)
            FROM Expedicao e
            WHERE e.inicioPrevisto <= :fimDoDia
              AND e.terminoPrevisto >= :inicioDoDia
              AND e.situacao = :situacao
            ORDER BY e.inicioPrevisto
            """)
    List<ExpedicaoResumoResponse> listarResumoPorPeriodoESituacao(
            @Param("inicioDoDia") LocalDateTime inicioDoDia,
            @Param("fimDoDia") LocalDateTime fimDoDia,
            @Param("situacao") SituacaoExpedicao situacao);

}
