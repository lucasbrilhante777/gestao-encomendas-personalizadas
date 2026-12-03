package br.edu.uniesp.encomendas.internal.material.dto;

import br.edu.uniesp.encomendas.internal.material.entity.UnidadeMedida;

public record CriarMaterialResponse(
        Long id,
        String nome,
        UnidadeMedida unidadeMedida) {
}
