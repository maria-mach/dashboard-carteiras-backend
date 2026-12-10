package br.edu.ifsp.carteiras.cotacoes.provider;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Provedor alternativo (fallback) acionado quando o provedor primario nao encontra o ativo ou falha (HU20).
 */
@Component
public class ProvedorSecundarioFallback implements ProvedorCotacao {

    private static final Map<String, BigDecimal> PRECOS_BACKUP = Map.of(
            "PETR4", new BigDecimal("38.50"),
            "VALE3", new BigDecimal("62.10"),
            "ITUB4", new BigDecimal("34.90"),
            "MXRF11", new BigDecimal("10.25"),
            "IVVB11", new BigDecimal("341.00"),
            "WEGE3", new BigDecimal("54.20"),
            "HGLG11", new BigDecimal("158.90")
    );

    @Override
    public String getNomeFonte() {
        return "PROVEDOR_SECUNDARIO_FALLBACK";
    }

    @Override
    public int getPrioridade() {
        return 2;
    }

    @Override
    public Optional<CotacaoExternaResult> obterCotacaoAtual(String ticker) {
        String normalizado = ticker.trim().toUpperCase();
        BigDecimal preco = PRECOS_BACKUP.get(normalizado);
        if (preco == null) {
            return Optional.empty();
        }
        return Optional.of(new CotacaoExternaResult(normalizado, preco, "BRL", getNomeFonte()));
    }
}
