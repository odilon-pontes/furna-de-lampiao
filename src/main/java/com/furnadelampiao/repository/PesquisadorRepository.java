package com.furnadelampiao.repository;

import com.furnadelampiao.model.Pesquisador;
import com.furnadelampiao.model.enums.Titulacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PesquisadorRepository extends JpaRepository<Pesquisador, Long> {

    List<Pesquisador> findByTitulacao(Titulacao titulacao);

    List<Pesquisador> findByAreaPrincipalPesquisa(String area);
}
