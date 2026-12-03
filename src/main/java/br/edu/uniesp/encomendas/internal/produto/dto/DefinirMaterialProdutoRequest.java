package br.edu.uniesp.encomendas.internal.produto.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DefinirMaterialProdutoRequest(
        @NotNull(message = "O material é obrigatório")
        Long materialId,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        BigDecimal quantidade
) {
}
