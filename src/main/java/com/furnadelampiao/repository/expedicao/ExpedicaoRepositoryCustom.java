package com.furnadelampiao.repository.expedicao;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.model.Expedicao;

public interface ExpedicaoRepositoryCustom {
    Page<Expedicao> buscaExpedicaoFiltro(ExpedicaoFiltro filtro, Pageable pageable);
}