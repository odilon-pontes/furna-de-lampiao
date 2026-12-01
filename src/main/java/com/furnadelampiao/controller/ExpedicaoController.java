package com.furnadelampiao.controller;

import com.furnadelampiao.dto.expedicao.ExpedicaoCreateRequest;
import com.furnadelampiao.dto.expedicao.ExpedicaoResponse;
import com.furnadelampiao.dto.expedicao.ExpedicaoUpdateRequest;
import com.furnadelampiao.service.ExpedicaoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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

    @GetMapping
    public List<ExpedicaoResponse> listar() {
        return service.listar();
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
}
