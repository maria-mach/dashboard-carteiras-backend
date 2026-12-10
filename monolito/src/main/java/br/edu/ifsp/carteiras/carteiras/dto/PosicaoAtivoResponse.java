package br.edu.ifsp.carteiras.carteiras.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PosicaoAtivoResponse(
        String ticker,
        Integer quantidade,
        BigDecimal precoMedio,
        BigDecimal valorInvestido,
        BigDecimal cotacaoAtual,
        BigDecimal valorAtual,
        BigDecimal lucroPrejuizo,
        BigDecimal rentabilidadePercentual,
        LocalDateTime cotacaoAtualizadaEm,
        String fonteCotacao,
        boolean cotacaoDesatualizada
) {
}
