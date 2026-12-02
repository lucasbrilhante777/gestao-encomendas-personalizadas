package br.edu.uniesp.encomendas.internal.material.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;

import java.math.BigDecimal;

public record MaterialResumoResponse(
        Long id,
        String nome,
        UnidadeMedida unidadeMedida,
        BigDecimal quantidadeEstoque,
        BigDecimal estoqueMinimo,
        BigDecimal custoUnitario,
        boolean abaixoDoMinimo,
        boolean ativo
) {
}
