package br.edu.ifsp.carteiras.cotacoes.provider;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

/**
 * Provedor primario simulado (representa uma API externa como Brapi/Yahoo Finance).
 * Opera offline com precos realistas para facilitar execucao local sem chave de API.
 */
@Component
public class ProvedorPrimarioSimulado implements ProvedorCotacao {

    private static final Map<String, BigDecimal> PRECOS_BASE = Map.of(
            "PETR4", new BigDecimal("38.90"),
            "VALE3", new BigDecimal("62.45"),
            "ITUB4", new BigDecimal("35.10"),
            "MXRF11", new BigDecimal("10.35"),
            "IVVB11", new BigDecimal("342.80"),
            "BBAS3", new BigDecimal("28.75")
    );

    @Override
    public String getNomeFonte() {
        return "PROVEDOR_PRIMARIO_B3_SIMULADO";
    }

    @Override
    public int getPrioridade() {
        return 1;
    }

    @Override
    public Optional<CotacaoExternaResult> obterCotacaoAtual(String ticker) {
        String normalizado = ticker.trim().toUpperCase();
        BigDecimal base = PRECOS_BASE.get(normalizado);
        if (base == null) {
            return Optional.empty();
        }
        // Pequena variacao deterministica baseada no minuto atual para simular mercado vivo
        int variacaoCentavos = (int) (System.currentTimeMillis() / 1000 % 5) - 2;
        BigDecimal precoAtualizado = base.add(BigDecimal.valueOf(variacaoCentavos).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
        return Optional.of(new CotacaoExternaResult(normalizado, precoAtualizado, "BRL", getNomeFonte()));
    }
}
