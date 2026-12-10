package br.edu.ifsp.carteiras.cotacoes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CotacaoResponse(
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
