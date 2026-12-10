package br.edu.ifsp.carteiras.cotacoes.provider;

import java.util.Optional;

/**
 * Contrato interno de abstracao de APIs de cotacao (HU20 / RNF1).
 * Permite substituir ou adicionar fontes externas sem alterar o restante da aplicacao.
 */
public interface ProvedorCotacao {

    String getNomeFonte();

    int getPrioridade();

    Optional<CotacaoExternaResult> obterCotacaoAtual(String ticker);
}
