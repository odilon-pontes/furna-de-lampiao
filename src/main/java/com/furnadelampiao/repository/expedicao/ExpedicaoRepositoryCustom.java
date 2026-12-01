package com.furnadelampiao.repository.expedicao;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;

public interface ExpedicaoRepositoryCustom {
    Page<ExpedicaoResumoResponse> buscaExpedicaoFiltro(ExpedicaoFiltro filtro, Pageable pageable);
}