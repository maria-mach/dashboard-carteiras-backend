package br.edu.ifsp.carteiras.cotacoes.api;

import java.util.Optional;

/**
 * Interface publica (fachada) do modulo de Cotacoes.
 * No Monolito Modular e implementada localmente por CotacaoService.
 * Apos a extracao para microsservico, passa a ser implementada por um cliente HTTP (RestClient).
 */
public interface CotacoesApi {

    Optional<CotacaoResumoDto> buscarCotacaoAtual(String ticker);
}
