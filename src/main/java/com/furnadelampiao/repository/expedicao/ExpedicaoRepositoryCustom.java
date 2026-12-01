package com.furnadelampiao.repository.expedicao;

import java.util.List;

import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.model.Expedicao;

public interface ExpedicaoRepositoryCustom {
    List<Expedicao> buscaExpedicaoFiltro(ExpedicaoFiltro filtro);
}