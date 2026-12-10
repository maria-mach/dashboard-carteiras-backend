package br.edu.ifsp.carteiras.cotacoes.repository;

import br.edu.ifsp.carteiras.cotacoes.entity.Cotacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CotacaoRepository extends JpaRepository<Cotacao, Long> {

    Optional<Cotacao> findTopByTickerOrderByDataReferenciaDescAtualizadaEmDesc(String ticker);

    Optional<Cotacao> findByTickerAndDataReferencia(String ticker, LocalDate dataReferencia);

    List<Cotacao> findByTickerOrderByDataReferenciaDesc(String ticker);

    List<Cotacao> findByTickerAndDataReferenciaBetweenOrderByDataReferenciaAsc(
            String ticker,
            LocalDate inicio,
            LocalDate fim
    );

    void deleteByTicker(String ticker);

    @Query("""
            SELECT c FROM Cotacao c
            WHERE c.dataReferencia = (
                SELECT MAX(c2.dataReferencia) FROM Cotacao c2 WHERE c2.ticker = c.ticker
            )
            ORDER BY c.ticker ASC
            """)
    List<Cotacao> findUltimasCotacoesDeTodosAtivos();
}
