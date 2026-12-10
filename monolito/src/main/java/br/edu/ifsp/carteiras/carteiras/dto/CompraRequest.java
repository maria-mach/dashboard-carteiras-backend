package br.edu.ifsp.carteiras.carteiras.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraRequest(
        @NotBlank(message = "Ticker e obrigatorio")
        String ticker,

        @NotNull(message = "Quantidade e obrigatoria")
        @Min(value = 1, message = "Quantidade deve ser no minimo 1")
        Integer quantidade,

        @NotNull(message = "Preco unitario e obrigatorio")
        @DecimalMin(value = "0.01", message = "Preco unitario deve ser maior que zero")
        BigDecimal precoUnitario,

        @DecimalMin(value = "0.00", message = "Taxas nao podem ser negativas")
        BigDecimal taxas,

        @NotNull(message = "Data da operacao e obrigatoria")
        LocalDate dataOperacao
) {
}
