package br.edu.ifsp.carteiras.carteiras.repository;

import br.edu.ifsp.carteiras.carteiras.entity.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByCarteiraIdOrderByDataOperacaoAscIdAsc(Long carteiraId);
}
