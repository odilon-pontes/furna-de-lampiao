package com.furnadelampiao.controller;

import com.furnadelampiao.dto.PaginaResponse;
import com.furnadelampiao.dto.caverna.CavernaCreateRequest;
import com.furnadelampiao.dto.caverna.CavernaResponse;
import com.furnadelampiao.dto.caverna.CavernaResumoResponse;
import com.furnadelampiao.dto.caverna.CavernaUpdateRequest;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import com.furnadelampiao.service.CavernaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

import java.net.URI;

@RestController
@RequestMapping(value = "/api/cavernas")
@Tag(name = "Cavernas")
public class CavernaController {

    private final CavernaService cavernaService;

    public CavernaController(CavernaService cavernaService) {
        this.cavernaService = cavernaService;
    }

    @PostMapping
    public ResponseEntity<CavernaResponse> criar(@Valid @RequestBody CavernaCreateRequest request) {
        CavernaResponse criada = cavernaService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public PaginaResponse<CavernaResumoResponse> listar(
            @RequestParam(required = false) UnidadeFederativa uf,
            @RequestParam(required = false) String municipio,
            @PageableDefault(size = 20, sort = "nomeOficial") Pageable pageable) {
        return cavernaService.listar(uf, municipio, pageable);
    }

    @GetMapping("/{id}")
    public CavernaResponse buscarPorId(@PathVariable Long id) {
        return cavernaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public CavernaResponse atualizar(@PathVariable Long id,
            @Valid @RequestBody CavernaUpdateRequest request) {
        return cavernaService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        cavernaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
