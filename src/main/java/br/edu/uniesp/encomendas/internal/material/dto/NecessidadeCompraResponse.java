package br.edu.uniesp.encomendas.internal.material.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;

import java.math.BigDecimal;

/**
 * Quanto comprar de cada material para atender as encomendas já confirmadas —
 * evita tanto a falta de material quanto compras acima do necessário.
 */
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
