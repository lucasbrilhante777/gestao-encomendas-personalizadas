package br.edu.uniesp.encomendas.internal.produto.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AtualizarProdutoRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição deve possuir no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "O preço base é obrigatório")
        @PositiveOrZero(message = "O preço base não pode ser negativo")
        BigDecimal precoBase,

        @NotNull(message = "O tempo de produção é obrigatório")
        @Positive(message = "O tempo de produção deve ser maior que zero")
        Integer tempoProducaoMinutos
) {
}
