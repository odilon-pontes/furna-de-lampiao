package com.furnadelampiao.service;

import com.furnadelampiao.dto.expedicao.*;
import com.furnadelampiao.dto.PaginaResponse;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.exception.*;
import com.furnadelampiao.mapper.ExpedicaoMapper;
import com.furnadelampiao.model.*;
import com.furnadelampiao.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpedicaoServiceTest {
    @Mock ExpedicaoRepository expedicaoRepository;
    @Mock ExpedicaoMapper expedicaoMapper;
    @Mock PlanoSegurancaRepository planoRepository;
    @Mock CavernaRepository cavernaRepository;
    @Mock SetorRepository setorRepository;
    @Mock ParticipacaoRepository participacaoRepository;
    @Mock MovimentacaoRepository movimentacaoRepository;
    @Mock ColetaCientificaRepository coletaRepository;
    @Mock RelatorioRepository relatorioRepository;
    @Mock AutorizacaoAmbientalRepository autorizacaoRepository;
    @InjectMocks ExpedicaoService service;

    private ExpedicaoCreateRequest request(String codigo, LocalDateTime inicio, LocalDateTime termino, List<Long> setores) {
        return new ExpedicaoCreateRequest(codigo, "Título", null, inicio, termino, BigDecimal.ZERO, 3,
                1L, setores, null);
    }

    private void nenhumaExpedicaoVinculada() {
        when(participacaoRepository.existsByExpedicaoId(7L)).thenReturn(false);
        when(movimentacaoRepository.existsByExpedicaoId(7L)).thenReturn(false);
        when(coletaRepository.existsByExpedicaoId(7L)).thenReturn(false);
        when(relatorioRepository.existsByExpedicaoId(7L)).thenReturn(false);
        when(autorizacaoRepository.existsByExpedicaoId(7L)).thenReturn(false);
    }

    @Test void criarComSucesso() {
        LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 10, 0);
        Caverna caverna = Caverna.builder().id(1L).build();
        Expedicao entidade = Expedicao.builder().planoSeguranca(PlanoSeguranca.builder().build()).build();
        ExpedicaoResponse response = mock(ExpedicaoResponse.class);
        when(expedicaoRepository.existsByCodigo("EXP-1")).thenReturn(false);
        when(cavernaRepository.findById(1L)).thenReturn(Optional.of(caverna));
        when(expedicaoMapper.toEntity(any(), eq(caverna), eq(List.of()))).thenReturn(entidade);
        when(planoRepository.save(any())).thenReturn(entidade.getPlanoSeguranca());
        when(expedicaoRepository.save(entidade)).thenReturn(entidade);
        when(expedicaoMapper.toResponse(entidade)).thenReturn(response);
        assertSame(response, service.criar(request("EXP-1", inicio, inicio.plusDays(1), List.of())));
    }

    @Test void codigoDuplicadoRetornaConflito() {
        when(expedicaoRepository.existsByCodigo("EXP-1")).thenReturn(true);
        assertThrows(ConflitoNegocioException.class, () -> service.criar(request("EXP-1", LocalDateTime.now(), LocalDateTime.now().plusDays(1), List.of())));
    }

    @Test void cavernaInexistenteRetorna404() {
        when(expedicaoRepository.existsByCodigo("EXP-1")).thenReturn(false);
        when(cavernaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(request("EXP-1", LocalDateTime.now(), LocalDateTime.now().plusDays(1), List.of())));
    }

    @Test void setorDeOutraCavernaRetorna400() {
        Caverna caverna = Caverna.builder().id(1L).build();
        Setor setor = Setor.builder().id(2L).caverna(Caverna.builder().id(9L).build()).build();
        when(expedicaoRepository.existsByCodigo("EXP-1")).thenReturn(false);
        when(cavernaRepository.findById(1L)).thenReturn(Optional.of(caverna));
        when(setorRepository.findById(2L)).thenReturn(Optional.of(setor));
        assertThrows(RegraNegocioException.class, () -> service.criar(request("EXP-1", LocalDateTime.now(), LocalDateTime.now().plusDays(1), List.of(2L))));
    }

    @Test void terminoMenorOuIgualAoInicioRetorna400() {
        LocalDateTime data = LocalDateTime.now();
        when(expedicaoRepository.existsByCodigo("EXP-1")).thenReturn(false);
        when(cavernaRepository.findById(1L)).thenReturn(Optional.of(Caverna.builder().id(1L).build()));
        assertThrows(RegraNegocioException.class, () -> service.criar(request("EXP-1", data, data, List.of())));
    }

    @Test void removerComDependenciaRetorna409() {
        when(expedicaoRepository.findById(7L)).thenReturn(Optional.of(Expedicao.builder().id(7L).build()));
        when(participacaoRepository.existsByExpedicaoId(7L)).thenReturn(true);
        assertThrows(ConflitoNegocioException.class, () -> service.remover(7L));
        verify(expedicaoRepository, never()).delete(any());
    }

    @Test void removerComSucessoApagaExpedicaoAntesDoPlano() {
        Expedicao expedicao = Expedicao.builder().id(7L).build();
        PlanoSeguranca plano = PlanoSeguranca.builder().build();
        when(expedicaoRepository.findById(7L)).thenReturn(Optional.of(expedicao));
        nenhumaExpedicaoVinculada();
        when(planoRepository.findByExpedicao_Id(7L)).thenReturn(Optional.of(plano));
        service.remover(7L);
        var ordem = inOrder(expedicaoRepository, planoRepository);
        ordem.verify(expedicaoRepository).delete(expedicao);
        ordem.verify(expedicaoRepository).flush();
        ordem.verify(planoRepository).delete(plano);
    }

    @Test void buscarPorIdInexistenteRetorna404() {
        when(expedicaoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test void buscarExpedicoesPaginadas() {
        ExpedicaoFiltro filtro = new ExpedicaoFiltro(null, null, null, null, null, null, null, null);
        Pageable pageable = PageRequest.of(0, 20);
        ExpedicaoResumoResponse item = new ExpedicaoResumoResponse("EXP-1", "Título", "Gruta",
                LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 2, 10, 0), null);
        Page<ExpedicaoResumoResponse> pagina = new PageImpl<>(List.of(item), pageable, 1);
        when(expedicaoRepository.buscaExpedicaoFiltro(filtro, pageable)).thenReturn(pagina);

        PaginaResponse<ExpedicaoResumoResponse> resultado = service.buscar(filtro, pageable);

        assertEquals(1, resultado.totalElements());
        assertEquals(0, resultado.page());
        assertEquals(20, resultado.size());
        assertEquals("EXP-1", resultado.content().get(0).codigo());
        verify(expedicaoRepository).buscaExpedicaoFiltro(filtro, pageable);
    }
}
