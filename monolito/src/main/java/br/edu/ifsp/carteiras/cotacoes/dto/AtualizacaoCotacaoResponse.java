package br.edu.ifsp.carteiras.cotacoes.dto;

public record AtualizacaoCotacaoResponse(
        boolean atualizadaComSucesso,
        boolean usouFallback,
        String mensagem,
        CotacaoResponse cotacao
) {
}
