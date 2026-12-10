package br.edu.ifsp.carteiras.cotacoes.provider;

import java.math.BigDecimal;

public record CotacaoExternaResult(
        String ticker,
        BigDecimal preco,
        String moeda,
        String nomeFonte
) {
}
