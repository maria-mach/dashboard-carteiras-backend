package br.edu.ifsp.carteiras.carteiras.dto;

import jakarta.validation.constraints.NotBlank;

public record CarteiraRequest(
        @NotBlank(message = "Nome da carteira e obrigatorio")
        String nome,
        String objetivo,
        String prazo,
        String perfilRisco
) {
}
