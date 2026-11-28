package com.furnadelampiao.repository;

import com.furnadelampiao.model.GuiaEspeleologico;
import com.furnadelampiao.model.enums.NivelCertificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GuiaEspeleologicoRepository extends JpaRepository<GuiaEspeleologico, Long> {

    List<GuiaEspeleologico> findByNivelCertificacao(NivelCertificacao nivel);

    @Query("SELECT g FROM GuiaEspeleologico g WHERE g.dataValidadeCertificacao < CURRENT_DATE")
    List<GuiaEspeleologico> listarCertificacoesVencidas();
}
