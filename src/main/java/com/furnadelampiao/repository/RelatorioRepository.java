package com.furnadelampiao.repository;

import com.furnadelampiao.model.Relatorio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RelatorioRepository extends JpaRepository<Relatorio, Long> {

    boolean existsByExpedicaoId(Long expedicaoId);

    Optional<Relatorio> findByExpedicaoId(Long expedicaoId);

    // buscarArquivoPorRelatorioId (@Lob arquivoCompleto) fica para a TUR-07.

    boolean existsByExpedicaoId(Long expedicaoId);
}
