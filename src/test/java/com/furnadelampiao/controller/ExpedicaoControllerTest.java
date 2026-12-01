package com.furnadelampiao.controller;

import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.exception.ConflitoNegocioException;
import com.furnadelampiao.exception.GlobalExceptionHandler;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.service.ExpedicaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ExpedicaoControllerTest {
    private ExpedicaoService service;
    private MockMvc mvc;
    private final ExpedicaoResponse response = new ExpedicaoResponse(1L, "EXP-1", "Título", null, "Gruta",
            null, null, null, null, 5, null, false, null, null, null);

    @BeforeEach void setup() {
        service = mock(ExpedicaoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ExpedicaoController(service))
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
}
