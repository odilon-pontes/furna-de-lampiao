package com.furnadelampiao.repository;

import com.furnadelampiao.dto.planoseguranca.MapaRotaArquivo;
import com.furnadelampiao.model.PlanoSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PlanoSegurancaRepository extends JpaRepository<PlanoSeguranca, Long> {

    Optional<PlanoSeguranca> findByExpedicao_Id(Long expedicaoId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE PlanoSeguranca p
               SET p.mapaRota = :conteudo,
                   p.mapaRotaNomeArquivo = :nomeArquivo,
                   p.mapaRotaContentType = :contentType,
                   p.mapaRotaTamanhoBytes = :tamanhoBytes
             WHERE p.id = :id
            """)
    int atualizarMapaRota(@Param("id") Long id,
            @Param("conteudo") byte[] conteudo,
            @Param("nomeArquivo") String nomeArquivo,
            @Param("contentType") String contentType,
            @Param("tamanhoBytes") Long tamanhoBytes);

    @Query("""
            SELECT new com.furnadelampiao.dto.planoseguranca.MapaRotaArquivo(
                p.mapaRota, p.mapaRotaContentType, p.mapaRotaNomeArquivo)
            FROM PlanoSeguranca p
            WHERE p.id = :id AND p.mapaRota IS NOT NULL
            """)
    Optional<MapaRotaArquivo> buscarMapaRota(@Param("id") Long id);
}
