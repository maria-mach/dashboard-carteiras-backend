package br.edu.ifsp.carteiras.cotacoes.config;

import br.edu.ifsp.carteiras.cotacoes.entity.Cotacao;
import br.edu.ifsp.carteiras.cotacoes.repository.CotacaoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Carga inicial de cotacoes no H2 para permitir testes imediatos ao subir a aplicacao.
 * Inclui um ativo propositalmente antigo (ITUB4) para demonstrar o alerta de dados desatualizados (HU21).
 */
@Configuration
public class CotacaoSeedConfig {

    @Bean
    CommandLineRunner seedCotacoes(CotacaoRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            LocalDate hoje = LocalDate.now();
            LocalDateTime agora = LocalDateTime.now();

            repository.saveAll(List.of(
                    new Cotacao("PETR4", new BigDecimal("36.50"), "BRL", hoje.minusDays(2), agora.minusDays(2), "CARGA_INICIAL"),
                    new Cotacao("PETR4", new BigDecimal("37.80"), "BRL", hoje.minusDays(1), agora.minusDays(1), "CARGA_INICIAL"),
                    new Cotacao("PETR4", new BigDecimal("38.90"), "BRL", hoje, agora.minusMinutes(5), "PROVEDOR_PRIMARIO_B3_SIMULADO"),

                    new Cotacao("MXRF11", new BigDecimal("10.15"), "BRL", hoje.minusDays(1), agora.minusDays(1), "CARGA_INICIAL"),
                    new Cotacao("MXRF11", new BigDecimal("10.35"), "BRL", hoje, agora.minusMinutes(10), "PROVEDOR_PRIMARIO_B3_SIMULADO"),

                    new Cotacao("VALE3", new BigDecimal("62.45"), "BRL", hoje, agora.minusMinutes(15), "PROVEDOR_PRIMARIO_B3_SIMULADO"),
                    new Cotacao("IVVB11", new BigDecimal("342.80"), "BRL", hoje, agora.minusMinutes(12), "PROVEDOR_PRIMARIO_B3_SIMULADO"),

                    // Cotacao propositalmente desatualizada (> 60 min) para demonstrar alerta da HU21
                    new Cotacao("ITUB4", new BigDecimal("35.10"), "BRL", hoje.minusDays(1), agora.minusHours(5), "PROVEDOR_PRIMARIO_B3_SIMULADO")
            ));
        };
    }
}
