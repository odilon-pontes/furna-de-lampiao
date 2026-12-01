package com.furnadelampiao.repository;

import com.furnadelampiao.model.Amostra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AmostraRepository extends JpaRepository<Amostra, Long> {

    List<Amostra> findByColetaCientificaId(Long coletaId);

    Optional<Amostra> findByCodCampo(String codCampo);
}
