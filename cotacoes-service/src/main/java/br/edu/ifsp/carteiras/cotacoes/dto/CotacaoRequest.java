package br.edu.ifsp.carteiras.cotacoes.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CotacaoRequest(
        @NotBlank(message = "Ticker e obrigatorio")
        String ticker,

        @NotNull(message = "Preco e obrigatorio")
        @DecimalMin(value = "0.01", message = "Preco deve ser maior que zero")
        BigDecimal preco,

        String moeda,

        @NotNull(message = "Data de referencia e obrigatoria")
        LocalDate dataReferencia,

        String fonte
) {
}
