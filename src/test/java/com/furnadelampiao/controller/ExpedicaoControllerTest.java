package com.furnadelampiao.controller;

import com.furnadelampiao.dto.PaginaResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.GlobalExceptionHandler;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.model.enums.NivelDificuldadeSetor;
import com.furnadelampiao.model.enums.SituacaoExpedicao;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import com.furnadelampiao.service.ExpedicaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExpedicaoControllerTest {
    private ExpedicaoService service;
    private MockMvc mvc;
    private final ExpedicaoResponse response = new ExpedicaoResponse(1L, "EXP-1", "Título", null, "Gruta",
            null, null, null, null, 5, null, false, null, null, null, null);

    @BeforeEach void setup() {
        service = mock(ExpedicaoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ExpedicaoController(service))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    private String body(String codigo) {
        return """
                {"codigo":"%s","titulo":"Título","objetivo":null,
                 "inicioPrevisto":"2026-01-01T10:00:00","terminoPrevisto":"2026-01-02T10:00:00",
                 "orcamentoAprovado":0,"qtdMaxParticipantes":5,"cavernaId":1,"setoresIds":[],
                 "planoSeguranca":{"procedimentosEvacuacao":["Evacuar"],
                 "pontoExternoEncontro":{"latitude":0,"longitude":0,"datumGeodesico":"WGS84"},
                 "tempoMaxSemComunicacao":10,"telefoneEmergencia":"123","necessidadeEquipeMedica":false}}
                """.formatted(codigo);
    }

    private PaginaResponse<ExpedicaoResumoResponse> pagina(List<ExpedicaoResumoResponse> itens) {
        return new PaginaResponse<>(itens, 0, 20, itens.size(), itens.isEmpty() ? 0 : 1);
    }

    @Test void post201ComLocation() throws Exception {
        when(service.criar(any())).thenReturn(response);
        mvc.perform(post("/api/expedicoes").contentType(MediaType.APPLICATION_JSON).content(body("EXP-1")))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "http://localhost/api/expedicoes/1"));
    }

    @Test void post400ComFieldErrors() throws Exception {
        mvc.perform(post("/api/expedicoes").contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[?(@.field == 'codigo')]").exists());
    }

    @Test void get404() throws Exception {
        when(service.buscarPorId(9L)).thenThrow(new RecursoNaoEncontradoException("Expedição não encontrada"));
        mvc.perform(get("/api/expedicoes/9")).andExpect(status().isNotFound());
    }

    @Test void put200() throws Exception {
        when(service.atualizar(eq(1L), any())).thenReturn(response);
        mvc.perform(put("/api/expedicoes/1").contentType(MediaType.APPLICATION_JSON).content(body("EXP-1")))
                .andExpect(status().isOk());
    }

    @Test void delete204() throws Exception {
        mvc.perform(delete("/api/expedicoes/1")).andExpect(status().isNoContent());
        verify(service).remover(1L);
    }

    @Test void delete409() throws Exception {
        doThrow(new ConflitoNegocioException("Possui participações vinculadas")).when(service).remover(1L);
        mvc.perform(delete("/api/expedicoes/1")).andExpect(status().isConflict());
    }

    // ------------------------------------------------ TUR-14: listagem com filtros

    @Test void listarSemFiltrosUsaPaginacaoPadrao() throws Exception {
        var item = new ExpedicaoResumoResponse("EXP-1", "Título", "Gruta",
                LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 2, 10, 0),
                SituacaoExpedicao.PLANEJADA);
        when(service.buscar(any(), any())).thenReturn(pagina(List.of(item)));
        mvc.perform(get("/api/expedicoes"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].codigo").value("EXP-1"))
                .andExpect(jsonPath("$.content[0].nomeCaverna").value("Gruta"))
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.totalPages").value(1));
        ArgumentCaptor<ExpedicaoFiltro> filtro = ArgumentCaptor.forClass(ExpedicaoFiltro.class);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(service).buscar(filtro.capture(), pageable.capture());
        assertEquals(new ExpedicaoFiltro(null, null, null, null, null, null, null, null), filtro.getValue());
        assertEquals(0, pageable.getValue().getPageNumber());
        assertEquals(20, pageable.getValue().getPageSize());
        assertNotNull(pageable.getValue().getSort().getOrderFor("inicioPrevisto"));
    }

    @Test void listarComUmFiltro() throws Exception {
        when(service.buscar(any(), any())).thenReturn(pagina(List.of()));
        mvc.perform(get("/api/expedicoes").param("situacao", "PLANEJADA")).andExpect(status().isOk());
        ArgumentCaptor<ExpedicaoFiltro> filtro = ArgumentCaptor.forClass(ExpedicaoFiltro.class);
        verify(service).buscar(filtro.capture(), any());
        assertEquals(SituacaoExpedicao.PLANEJADA, filtro.getValue().situacao());
        assertNull(filtro.getValue().caverna());
        assertNull(filtro.getValue().participante());
        assertNull(filtro.getValue().setor());
        assertNull(filtro.getValue().orcamentoMinimo());
    }

    @Test void listarComFiltrosCombinados() throws Exception {
        when(service.buscar(any(), any())).thenReturn(pagina(List.of()));
        mvc.perform(get("/api/expedicoes").param("situacao", "AUTORIZADA")
                        .param("inicio", "2026-01-01T00:00:00").param("termino", "2026-12-31T23:59:59")
                        .param("cavernaId", "3").param("cavernaNome", "lampi").param("cavernaUf", "PB")
                        .param("orcamentoMinimo", "1000.50").param("orcamentoMaximo", "9000")
                        .param("participanteId", "7").param("participanteNome", "ana")
                        .param("setorId", "11").param("setorDificuldade", "ALTO")
                        .param("page", "2").param("size", "5").param("sort", "orcamentoAprovado,desc"))
                .andExpect(status().isOk());
        ArgumentCaptor<ExpedicaoFiltro> filtro = ArgumentCaptor.forClass(ExpedicaoFiltro.class);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(service).buscar(filtro.capture(), pageable.capture());
        ExpedicaoFiltro f = filtro.getValue();
        assertEquals(SituacaoExpedicao.AUTORIZADA, f.situacao());
        assertEquals(LocalDateTime.of(2026, 1, 1, 0, 0), f.inicio());
        assertEquals(LocalDateTime.of(2026, 12, 31, 23, 59, 59), f.termino());
        assertEquals(3L, f.caverna().id()); assertEquals("lampi", f.caverna().nome());
        assertEquals(UnidadeFederativa.PB, f.caverna().uf());
        assertEquals(new BigDecimal("1000.50"), f.orcamentoMinimo());
        assertEquals(new BigDecimal("9000"), f.orcamentoMaximo());
        assertEquals(7L, f.participante().id()); assertEquals("ana", f.participante().nome());
        assertEquals(11L, f.setor().id()); assertEquals(NivelDificuldadeSetor.ALTO, f.setor().dificuldade());
        assertEquals(PageRequest.of(2, 5).getPageNumber(), pageable.getValue().getPageNumber());
        assertEquals(5, pageable.getValue().getPageSize());
        assertEquals("DESC", pageable.getValue().getSort().getOrderFor("orcamentoAprovado").getDirection().name());
    }

    @Test void listarZeroResultadosDevolve200ComListaVazia() throws Exception {
        when(service.buscar(any(), any())).thenReturn(pagina(List.of()));
        mvc.perform(get("/api/expedicoes").param("orcamentoMinimo", "999999999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0)).andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test void listarComSituacaoInvalidaDevolve400() throws Exception {
        mvc.perform(get("/api/expedicoes").param("situacao", "INEXISTENTE"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(service);
    }

    @Test void listarComDataInvalidaDevolve400() throws Exception {
        mvc.perform(get("/api/expedicoes").param("inicio", "abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(service);
    }

    @Test void listarComOrdenacaoInvalidaDevolve400() throws Exception {
        when(service.buscar(any(), any())).thenThrow(new RegraNegocioException("Campo de ordenação inválido: foo"));
        mvc.perform(get("/api/expedicoes").param("sort", "foo"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Campo de ordenação inválido: foo"));
    }
}
