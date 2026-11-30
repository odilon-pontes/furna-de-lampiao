package com.furnadelampiao.repository;

import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CavernaRepository extends JpaRepository<Caverna, Long>, JpaSpecificationExecutor<Caverna> {

    boolean existsByCodCadastroAmbiental(String codCadastroAmbiental);

    boolean existsByCodCadastroAmbientalAndIdNot(String codCadastroAmbiental, Long id);

    Optional<Caverna> findByCodCadastroAmbiental(String codCadastroAmbiental);

    List<Caverna> findByUf(UnidadeFederativa uf);

    List<Caverna> findByAcessoAtualmentePermitidoTrue();
}
