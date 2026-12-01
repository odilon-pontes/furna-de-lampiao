package com.furnadelampiao.repository;

import com.furnadelampiao.model.Equipamento;
import com.furnadelampiao.model.enums.SituacaoOperacional;
import com.furnadelampiao.model.enums.TipoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    Optional<Equipamento> findByCodPatrimonial(String codPatrimonial);

    List<Equipamento> findByTipo(TipoEquipamento tipo);

    List<Equipamento> findBySituacaoOperacional(SituacaoOperacional situacao);
}
