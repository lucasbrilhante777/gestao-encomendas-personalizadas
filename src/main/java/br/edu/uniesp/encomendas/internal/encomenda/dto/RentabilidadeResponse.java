package br.edu.uniesp.encomendas.internal.encomenda.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Ajuda o proprietário a ver quais encomendas deram lucro, custaram mais ou geraram retrabalho. */
public record RentabilidadeResponse(
        String codigo,
        String cliente,
        LocalDate dataEntrega,
        BigDecimal valorItens,
        BigDecimal desconto,
        BigDecimal valorFinal,
        BigDecimal custoMateriais,
        BigDecimal margem,
        BigDecimal margemPercentual,
        long alteracoes,
        long retrabalhos
) {
}
