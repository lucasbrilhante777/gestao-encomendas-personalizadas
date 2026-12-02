package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AplicarDescontoRequest(
        @NotNull(message = "Informe o colaborador responsável pela ação")
        Long colaboradorId,

        @NotNull(message = "O valor do desconto é obrigatório")
        @PositiveOrZero(message = "O desconto não pode ser negativo")
        BigDecimal valor,

        @NotBlank(message = "O motivo do desconto é obrigatório")
        @Size(max = 255, message = "O motivo deve possuir no máximo 255 caracteres")
        String motivo
) {
}
