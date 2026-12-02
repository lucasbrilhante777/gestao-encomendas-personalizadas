package br.edu.uniesp.encomendas.internal.material.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CriarMaterialRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String nome,

        @NotNull(message = "A unidade de medida é obrigatória")
        UnidadeMedida unidadeMedida,

        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        BigDecimal estoqueMinimo,

        @NotNull(message = "O custo unitário é obrigatório")
        @PositiveOrZero(message = "O custo unitário não pode ser negativo")
        BigDecimal custoUnitario
) {
}
