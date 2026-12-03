package br.edu.uniesp.encomendas.internal.material.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;

import java.math.BigDecimal;

public record NecessidadeCompraResponse(
        Long materialId,
        String nome,
        UnidadeMedida unidadeMedida,
        BigDecimal quantidadeEmEstoque,
        BigDecimal quantidadeNecessaria,
        BigDecimal quantidadeAComprar,
        BigDecimal custoEstimado,
        long encomendasAfetadas
) {
}
