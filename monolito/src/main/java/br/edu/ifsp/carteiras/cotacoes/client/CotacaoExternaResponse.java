package br.edu.ifsp.carteiras.cotacoes.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Representacao do payload JSON devolvido pelo microsservico externo cotacoes-service.
 * Isolado na Camada Anticorrupcao (ACL) para proteger o restante do monolito de mudancas externas.
 */
public record CotacaoExternaResponse(
        Long id,
        String ticker,
        BigDecimal preco,
        String moeda,
        LocalDate dataReferencia,
        LocalDateTime atualizadaEm,
        String fonte,
        boolean desatualizada,
        String aviso
) {
}
