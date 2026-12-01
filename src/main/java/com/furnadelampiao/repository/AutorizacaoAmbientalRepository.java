package com.furnadelampiao.repository;

import com.furnadelampiao.model.AutorizacaoAmbiental;
import com.furnadelampiao.model.enums.SituacaoAutorizacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacaoAmbientalRepository extends JpaRepository<AutorizacaoAmbiental, Long> {

    boolean existsByExpedicaoId(Long expedicaoId);

    long countByExpedicaoIdAndSituacao(Long expedicaoId, SituacaoAutorizacao situacao);

    /** Mesma contagem, ignorando a propria autorizacao (usado na atualizacao). */
    long countByExpedicaoIdAndSituacaoAndIdNot(Long expedicaoId, SituacaoAutorizacao situacao, Long autorizacaoId);

    boolean existsByExpedicaoId(Long expedicaoId);
}
