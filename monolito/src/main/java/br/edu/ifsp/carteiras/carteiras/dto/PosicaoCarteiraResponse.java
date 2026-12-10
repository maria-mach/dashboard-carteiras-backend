package br.edu.ifsp.carteiras.carteiras.dto;

import java.math.BigDecimal;
import java.util.List;

public record PosicaoCarteiraResponse(
        Long carteiraId,
        String nomeCarteira,
        String objetivo,
        BigDecimal totalInvestido,
        BigDecimal patrimonioAtual,
        BigDecimal lucroPrejuizoTotal,
        BigDecimal rentabilidadeTotalPercentual,
        boolean possuiCotacaoDesatualizada,
        List<PosicaoAtivoResponse> ativos
) {
}
