package br.edu.uniesp.encomendas.internal.material.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Correção do estoque após uma contagem física (inventário). */
public record AjusteEstoqueRequest(
        @NotNull(message = "A quantidade contada é obrigatória")
        @PositiveOrZero(message = "A quantidade contada não pode ser negativa")
        BigDecimal quantidadeContada
) {
}
