package br.edu.ifsp.carteiras.performance.dto;

import java.math.BigDecimal;

public record PerformanceRealDummyResponse(
        Long carteiraId,
        String periodo,
        String indiceInflacao,
        BigDecimal rentabilidadeNominalPercentual,
        BigDecimal inflacaoAcumuladaPercentual,
        BigDecimal rentabilidadeRealPercentual,
        String observacao
) {
}
