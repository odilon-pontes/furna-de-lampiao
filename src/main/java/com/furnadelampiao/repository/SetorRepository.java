package com.furnadelampiao.repository;

import com.furnadelampiao.model.Setor;
import com.furnadelampiao.model.enums.NivelDificuldadeSetor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SetorRepository extends JpaRepository<Setor, Long> {

    List<Setor> findByCavernaId(Long cavernaId);

    List<Setor> findByNivelEstimadoDificuldade(NivelDificuldadeSetor nivel);
}
