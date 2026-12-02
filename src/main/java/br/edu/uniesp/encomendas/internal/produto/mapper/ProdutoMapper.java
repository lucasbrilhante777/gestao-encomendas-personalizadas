package br.edu.uniesp.encomendas.internal.produto.mapper;

import br.edu.uniesp.encomendas.internal.produto.dto.CriarProdutoRequest;
import br.edu.uniesp.encomendas.internal.produto.dto.CriarProdutoResponse;
import br.edu.uniesp.encomendas.internal.produto.dto.ProdutoResumoResponse;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ProdutoMapper {

    private ProdutoMapper() {
    }

    public static ProdutoEntity paraEntidade(CriarProdutoRequest request) {
        return new ProdutoEntity(request.nome(), request.descricao(), request.precoBase(), request.tempoProducaoMinutos());
    }

    public static CriarProdutoResponse paraResposta(ProdutoEntity produto) {
        return new CriarProdutoResponse(produto.getId(), produto.getNome(), produto.getPrecoBase());
    }

    public static ProdutoResumoResponse paraResumoResposta(ProdutoEntity produto) {
        BigDecimal custoPorUnidade = produto.getMateriais().stream()
                .map(pm -> pm.getQuantidade().multiply(pm.getMaterial().getCustoUnitario()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new ProdutoResumoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPrecoBase(),
                produto.getTempoProducaoMinutos(),
                custoPorUnidade,
                produto.isAtivo(),
                produto.getMateriais().stream()
                        .map(pm -> new ProdutoResumoResponse.MaterialDoProduto(
                                pm.getMaterial().getId(),
                                pm.getMaterial().getNome(),
                                pm.getMaterial().getUnidadeMedida(),
                                pm.getQuantidade()))
                        .toList()
        );
    }
}
