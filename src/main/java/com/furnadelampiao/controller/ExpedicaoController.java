package com.furnadelampiao.controller;

import com.furnadelampiao.dto.PaginaResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoUpdateRequest;
import com.furnadelampiao.dto.expedicao.filtro.CavernaCampos;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.dto.expedicao.filtro.ParticipanteCampos;
import com.furnadelampiao.dto.expedicao.filtro.SetorCampos;
import com.furnadelampiao.model.enums.NivelDificuldadeSetor;
import com.furnadelampiao.model.enums.SituacaoExpedicao;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import com.furnadelampiao.service.ExpedicaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;

@RestController
@RequestMapping(value = "/api/expedicoes")
@Tag(name = "Expedicoes")
public class ExpedicaoController {

    private final ExpedicaoService service;

    public ExpedicaoController(ExpedicaoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ExpedicaoResponse> criar(@Valid @RequestBody ExpedicaoCreateRequest request) {
        ExpedicaoResponse criada = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @Operation(summary = "Lista expedições com filtros opcionais e paginação",
            description = "Todos os filtros são opcionais e combinados com AND. "
                    + "Período: retorna expedições que se sobrepõem ao intervalo [inicio, termino]. "
                    + "Ordenação permitida (sort): id, situacao, inicioPrevisto, terminoPrevisto, orcamentoAprovado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de expedições (pode ser vazia)"),
            @ApiResponse(responseCode = "400", description = "Filtro, data ou ordenação inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão")
    })
    @GetMapping
    public PaginaResponse<ExpedicaoResumoResponse> listar(
            @Parameter(description = "Situação da expedição")
            @RequestParam(required = false) SituacaoExpedicao situacao,
            @Parameter(description = "Início do período (ISO-8601, ex.: 2026-01-01T00:00:00)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(description = "Término do período (ISO-8601, ex.: 2026-12-31T23:59:59)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime termino,
            @Parameter(description = "Id da caverna")
            @RequestParam(required = false) Long cavernaId,
            @Parameter(description = "Nome da caverna (contém, sem diferenciar maiúsculas)")
            @RequestParam(required = false) String cavernaNome,
            @Parameter(description = "UF da caverna")
            @RequestParam(required = false) UnidadeFederativa cavernaUf,
            @Parameter(description = "Orçamento aprovado mínimo")
            @RequestParam(required = false) BigDecimal orcamentoMinimo,
            @Parameter(description = "Orçamento aprovado máximo")
            @RequestParam(required = false) BigDecimal orcamentoMaximo,
            @Parameter(description = "Id da pessoa participante")
            @RequestParam(required = false) Long participanteId,
            @Parameter(description = "Nome do participante (contém, sem diferenciar maiúsculas)")
            @RequestParam(required = false) String participanteNome,
            @Parameter(description = "Id do setor visitado")
            @RequestParam(required = false) Long setorId,
            @Parameter(description = "Dificuldade estimada do setor visitado")
            @RequestParam(required = false) NivelDificuldadeSetor setorDificuldade,
            @PageableDefault(size = 20, sort = "inicioPrevisto") Pageable pageable) {

        CavernaCampos caverna = (cavernaId != null || temTexto(cavernaNome) || cavernaUf != null)
                ? new CavernaCampos(cavernaId, cavernaNome, cavernaUf) : null;
        ParticipanteCampos participante = (participanteId != null || temTexto(participanteNome))
                ? new ParticipanteCampos(participanteId, participanteNome) : null;
        SetorCampos setor = (setorId != null || setorDificuldade != null)
                ? new SetorCampos(setorId, setorDificuldade) : null;

        ExpedicaoFiltro filtro = new ExpedicaoFiltro(situacao, inicio, termino, caverna,
                orcamentoMinimo, orcamentoMaximo, participante, setor);
        return service.buscar(filtro, pageable);
    }

    @GetMapping("/{id}")
    public ExpedicaoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ExpedicaoResponse atualizar(@PathVariable Long id,
            @Valid @RequestBody ExpedicaoUpdateRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
