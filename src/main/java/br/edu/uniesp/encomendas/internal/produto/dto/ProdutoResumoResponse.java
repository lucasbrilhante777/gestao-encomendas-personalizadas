package br.edu.uniesp.encomendas.internal.produto.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;

import java.math.BigDecimal;
import java.util.List;

public record ProdutoResumoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal precoBase,
        Integer tempoProducaoMinutos,
        BigDecimal custoMateriaisPorUnidade,
        boolean ativo,
        List<MaterialDoProduto> materiais
) {
    public record MaterialDoProduto(
            Long materialId,
            String nome,
            UnidadeMedida unidadeMedida,
            BigDecimal quantidadePorUnidade
    ) {
    }
}
