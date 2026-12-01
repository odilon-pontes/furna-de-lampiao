package com.furnadelampiao.repository;

import com.furnadelampiao.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    boolean existsByExpedicaoId(Long expedicaoId);

    List<Movimentacao> findByPessoaId(Long pessoaId);

    List<Movimentacao> findByExpedicaoId(Long expedicaoId);

    List<Movimentacao> findByEquipamentoId(Long equipamentoId);

    boolean existsByEquipamentoIdAndDataDevolucaoIsNull(Long equipamentoId);

    boolean existsByExpedicaoId(Long expedicaoId);
}
