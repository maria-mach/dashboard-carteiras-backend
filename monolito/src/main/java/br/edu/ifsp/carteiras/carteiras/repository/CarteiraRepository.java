package br.edu.ifsp.carteiras.carteiras.repository;

import br.edu.ifsp.carteiras.carteiras.entity.Carteira;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarteiraRepository extends JpaRepository<Carteira, Long> {
}
