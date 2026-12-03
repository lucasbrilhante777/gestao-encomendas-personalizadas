package br.edu.uniesp.encomendas.internal.material.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Chegada de uma compra de material. */
public record EntradaMaterialRequest(
        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        BigDecimal quantidade,

        @NotNull(message = "O custo unitário da compra é obrigatório")
        @PositiveOrZero(message = "O custo unitário não pode ser negativo")
        BigDecimal custoUnitario
) {
}
