package br.edu.ifsp.carteiras.cotacoes.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO publico exposto na fronteira do modulo de Cotacoes.
 * Outros modulos nunca acessam a entidade JPA Cotacao diretamente.
 */
public record CotacaoResumoDto(
        String ticker,
        BigDecimal preco,
        String moeda,
        LocalDate dataReferencia,
        LocalDateTime atualizadaEm,
        String fonte,
        boolean desatualizada
) {
}
