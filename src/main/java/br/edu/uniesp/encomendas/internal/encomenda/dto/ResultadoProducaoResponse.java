package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.util.List;

public record ResultadoProducaoResponse(
        String codigo,
        StatusEncomenda status,
        boolean producaoIniciada,
        BigDecimal custoMateriais,
        List<MaterialFaltante> materiaisFaltantes
) {
    public record MaterialFaltante(
            Long materialId,
            String material,
            BigDecimal necessario,
            BigDecimal emEstoque,
            BigDecimal faltante
    ) {
    }
}
