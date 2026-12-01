package com.furnadelampiao.repository;

import com.furnadelampiao.model.Participacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipacaoRepository extends JpaRepository<Participacao, Long> {

    boolean existsByExpedicaoId(Long expedicaoId);

    List<Participacao> findByPessoaId(Long pessoaId);

    List<Participacao> findByExpedicaoId(Long expedicaoId);

    boolean existsByExpedicaoId(Long expedicaoId);
}
