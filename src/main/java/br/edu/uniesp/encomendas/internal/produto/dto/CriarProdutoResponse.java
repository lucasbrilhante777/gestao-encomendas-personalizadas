package br.edu.uniesp.encomendas.internal.produto.dto;

import java.math.BigDecimal;

public record CriarProdutoResponse(
        Long id,
        String nome,
        BigDecimal precoBase) {
}
