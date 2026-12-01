package com.furnadelampiao.controller;

import com.furnadelampiao.dto.planoseguranca.MapaRotaArquivo;
import com.furnadelampiao.dto.planoseguranca.MapaRotaResponse;
import com.furnadelampiao.service.PlanoSegurancaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping(value = "/api/planos-seguranca")
@Tag(name = "PlanoSeguranca")
public class PlanoSegurancaController {

    private final PlanoSegurancaService planoSegurancaService;

    public PlanoSegurancaController(PlanoSegurancaService planoSegurancaService) {
        this.planoSegurancaService = planoSegurancaService;
    }

    @PutMapping(path = "/{id}/mapa-rota", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MapaRotaResponse enviarMapaRota(@PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo) {
        return planoSegurancaService.salvarMapaRota(id, arquivo);
    }

    @GetMapping("/{id}/mapa-rota")
    public ResponseEntity<byte[]> baixarMapaRota(@PathVariable Long id) {
        MapaRotaArquivo mapa = planoSegurancaService.baixarMapaRota(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(mapa.contentType()))
                .contentLength(mapa.conteudo().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(mapa.nomeArquivo(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(mapa.conteudo());
    }
}
