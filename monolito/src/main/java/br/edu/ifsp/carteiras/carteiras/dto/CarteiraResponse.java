package br.edu.ifsp.carteiras.carteiras.dto;

import br.edu.ifsp.carteiras.carteiras.entity.StatusCarteira;

public record CarteiraResponse(
        Long id,
        String nome,
        String objetivo,
        String prazo,
        String perfilRisco,
        StatusCarteira status
) {
}
