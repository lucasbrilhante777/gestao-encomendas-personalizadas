package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ItemEncomendaRequest(
        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        /* Opcional: se não informado, usa o preço base do produto. */
        @PositiveOrZero(message = "O preço unitário não pode ser negativo")
        BigDecimal precoUnitario,

        @NotBlank(message = "Descreva a personalização (nome, cores, tema, arte...)")
        @Size(max = 1000, message = "A personalização deve possuir no máximo 1000 caracteres")
        String personalizacao
) {
}
