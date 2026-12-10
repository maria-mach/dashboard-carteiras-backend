package br.edu.ifsp.carteiras.usuarios.dto;

public record UsuarioDummyResponse(
        Long id,
        String nome,
        String email,
        String perfil,
        String observacao
) {
}
