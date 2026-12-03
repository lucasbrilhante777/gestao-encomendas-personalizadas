package br.edu.uniesp.encomendas.internal.material.mapper;

import br.edu.uniesp.encomendas.internal.material.dto.CriarMaterialRequest;
import br.edu.uniesp.encomendas.internal.material.dto.CriarMaterialResponse;
import br.edu.uniesp.encomendas.internal.material.dto.MaterialResumoResponse;
import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;

public final class MaterialMapper {

    private MaterialMapper() {
    }

    public static MaterialEntity paraEntidade(CriarMaterialRequest request) {
        return new MaterialEntity(request.nome(), request.unidadeMedida(), request.estoqueMinimo(), request.custoUnitario());
    }

    public static CriarMaterialResponse paraResposta(MaterialEntity material) {
        return new CriarMaterialResponse(material.getId(), material.getNome(), material.getUnidadeMedida());
    }

    public static MaterialResumoResponse paraResumoResposta(MaterialEntity material) {
        return new MaterialResumoResponse(
                material.getId(),
                material.getNome(),
                material.getUnidadeMedida(),
                material.getQuantidadeEstoque(),
                material.getEstoqueMinimo(),
                material.getCustoUnitario(),
                material.estaAbaixoDoMinimo(),
                material.isAtivo()
        );
    }
}
