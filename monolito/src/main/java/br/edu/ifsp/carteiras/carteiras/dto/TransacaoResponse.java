package br.edu.ifsp.carteiras.carteiras.dto;

import br.edu.ifsp.carteiras.carteiras.entity.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponse(
        Long id,
        Long carteiraId,
        String ticker,
        TipoTransacao tipo,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal taxas,
        BigDecimal custoTotal,
        LocalDate dataOperacao
) {
}
