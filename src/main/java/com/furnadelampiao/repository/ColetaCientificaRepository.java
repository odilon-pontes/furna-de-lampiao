package com.furnadelampiao.repository;

import com.furnadelampiao.model.ColetaCientifica;
import com.furnadelampiao.model.enums.MetodoEmpregado;
import com.furnadelampiao.model.enums.SituacaoValidacaoColeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ColetaCientificaRepository extends JpaRepository<ColetaCientifica, Long> {

    boolean existsByExpedicaoId(Long expedicaoId);

    List<ColetaCientifica> findByPesquisadorId(Long pesquisadorId);

    List<ColetaCientifica> findByExpedicaoId(Long expedicaoId);

    List<ColetaCientifica> findBySetorId(Long setorId);

    List<ColetaCientifica> findBySituacaoValidacao(SituacaoValidacaoColeta situacao);

    List<ColetaCientifica> findByMetodoEmpregado(MetodoEmpregado metodo);

    List<ColetaCientifica> findByDataHoraColetaBetween(LocalDateTime inicio, LocalDateTime fim);

    boolean existsByExpedicaoId(Long expedicaoId);
}
