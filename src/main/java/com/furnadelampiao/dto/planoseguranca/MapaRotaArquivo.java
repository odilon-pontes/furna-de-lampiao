package com.furnadelampiao.dto.planoseguranca;

/** Uso interno (service -> controller) e alvo da constructor expression do repositorio. */
public record MapaRotaArquivo(byte[] conteudo, String contentType, String nomeArquivo) {
}
