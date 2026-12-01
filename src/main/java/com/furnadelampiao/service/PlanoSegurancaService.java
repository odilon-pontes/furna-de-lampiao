package com.furnadelampiao.service;

import com.furnadelampiao.dto.planoseguranca.MapaRotaArquivo;
import com.furnadelampiao.dto.planoseguranca.MapaRotaResponse;
import com.furnadelampiao.exception.RecursoNaoEncontradoException;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.repository.PlanoSegurancaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class PlanoSegurancaService {

    private record TipoPermitido(String contentType, String extensao, byte[] assinatura) {
        boolean confere(byte[] conteudo) {
            return conteudo.length >= assinatura.length
                    && Arrays.equals(Arrays.copyOfRange(conteudo, 0, assinatura.length), assinatura);
        }
    }

    private static final List<TipoPermitido> TIPOS = List.of(
            new TipoPermitido("application/pdf", ".pdf",
                    new byte[] { 0x25, 0x50, 0x44, 0x46, 0x2D }),
            new TipoPermitido("image/png", ".png",
                    new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A }),
            new TipoPermitido("image/jpeg", ".jpg",
                    new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }));

    private final PlanoSegurancaRepository planoSegurancaRepository;
    private final DataSize tamanhoMaximo;

    public PlanoSegurancaService(PlanoSegurancaRepository planoSegurancaRepository,
            @Value("${app.upload.mapa-rota.max-size:5MB}") DataSize tamanhoMaximo) {
        this.planoSegurancaRepository = planoSegurancaRepository;
        this.tamanhoMaximo = tamanhoMaximo;
    }

    @Transactional
    public MapaRotaResponse salvarMapaRota(Long planoId, MultipartFile arquivo) {
        if (!planoSegurancaRepository.existsById(planoId)) {
            throw planoNaoEncontrado(planoId);
        }
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("O arquivo do mapa de rota é obrigatório e não pode estar vazio.");
        }
        if (arquivo.getSize() > tamanhoMaximo.toBytes()) {
            throw new MaxUploadSizeExceededException(tamanhoMaximo.toBytes());
        }

        String declarado = normalizar(arquivo.getContentType());
        TipoPermitido tipo = TIPOS.stream()
                .filter(t -> t.contentType().equals(declarado))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Tipo de arquivo não permitido: '" + declarado + "'. Permitidos: "
                                + TIPOS.stream().map(TipoPermitido::contentType).toList() + "."));

        byte[] conteudo = ler(arquivo);
        if (!tipo.confere(conteudo)) {
            throw new RegraNegocioException(
                    "O conteúdo do arquivo não corresponde ao tipo declarado (" + tipo.contentType() + ").");
        }

        String nome = nomeSeguro(arquivo.getOriginalFilename(), tipo);
        int atualizados = planoSegurancaRepository.atualizarMapaRota(
                planoId, conteudo, nome, tipo.contentType(), (long) conteudo.length);
        if (atualizados == 0) {
            throw planoNaoEncontrado(planoId);
        }
        return new MapaRotaResponse(nome, tipo.contentType(), conteudo.length);
    }

    @Transactional(readOnly = true)
    public MapaRotaArquivo baixarMapaRota(Long planoId) {
        return planoSegurancaRepository.buscarMapaRota(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Mapa de rota não encontrado para o plano de segurança: " + planoId));
    }

    private static RecursoNaoEncontradoException planoNaoEncontrado(Long id) {
        return new RecursoNaoEncontradoException("Plano de segurança não encontrado: " + id);
    }

    private static byte[] ler(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo enviado.", e);
        }
    }

    /** Remove parametros ("; charset=...") e normaliza caixa. */
    private static String normalizar(String contentType) {
        if (contentType == null) {
            return "";
        }
        int i = contentType.indexOf(';');
        return (i >= 0 ? contentType.substring(0, i) : contentType).trim().toLowerCase(Locale.ROOT);
    }

    /** Apenas o nome do arquivo (sem diretorios), sem caracteres de controle, ate 255 chars. */
    private static String nomeSeguro(String original, TipoPermitido tipo) {
        String nome = original == null ? null : StringUtils.getFilename(StringUtils.cleanPath(original));
        nome = nome == null ? "" : nome.replaceAll("\\p{Cntrl}", "").trim();
        if (nome.isEmpty()) {
            nome = "mapa-rota" + tipo.extensao();
        }
        return nome.length() > 255 ? nome.substring(nome.length() - 255) : nome;
    }
}
