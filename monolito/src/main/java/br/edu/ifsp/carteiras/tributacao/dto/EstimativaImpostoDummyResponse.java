package br.edu.ifsp.carteiras.tributacao.dto;

import java.math.BigDecimal;

public record EstimativaImpostoDummyResponse(
        Long carteiraId,
        String competencia,
        BigDecimal lucroApurado,
        BigDecimal prejuizoCompensado,
        BigDecimal aliquotaAplicadaPercentual,
        BigDecimal impostoEstimado,
        String avisoLegal
) {
}
