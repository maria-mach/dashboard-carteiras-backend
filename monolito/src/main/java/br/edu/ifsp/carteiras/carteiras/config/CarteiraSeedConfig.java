package br.edu.ifsp.carteiras.carteiras.config;

import br.edu.ifsp.carteiras.carteiras.entity.Carteira;
import br.edu.ifsp.carteiras.carteiras.entity.TipoTransacao;
import br.edu.ifsp.carteiras.carteiras.entity.Transacao;
import br.edu.ifsp.carteiras.carteiras.repository.CarteiraRepository;
import br.edu.ifsp.carteiras.carteiras.repository.TransacaoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga inicial de uma carteira de exemplo com compras de PETR4 e MXRF11
 * para demonstrar o fluxo ponta a ponta imediatamente apos subir o backend.
 */
@Configuration
public class CarteiraSeedConfig {

    @Bean
    CommandLineRunner seedCarteiras(CarteiraRepository carteiraRepository, TransacaoRepository transacaoRepository) {
        return args -> {
            if (carteiraRepository.count() > 0) {
                return;
            }
            Carteira aposentadoria = carteiraRepository.save(
                    new Carteira("Aposentadoria", "Construcao de renda passiva de longo prazo", "Longo prazo (15+ anos)", "MODERADO")
            );
            transacaoRepository.saveAll(List.of(
                    new Transacao(aposentadoria.getId(), "PETR4", TipoTransacao.COMPRA, 100, new BigDecimal("35.00"), new BigDecimal("4.50"), LocalDate.now().minusDays(30)),
                    new Transacao(aposentadoria.getId(), "MXRF11", TipoTransacao.COMPRA, 200, new BigDecimal("10.00"), new BigDecimal("0.00"), LocalDate.now().minusDays(15))
            ));
        };
    }
}
