package br.edu.uniesp.encomendas.internal.entrega.mapper;

import br.edu.uniesp.encomendas.internal.entrega.dto.EntregaResponse;
import br.edu.uniesp.encomendas.internal.entrega.entity.EntregaEntity;

public final class EntregaMapper {

    private EntregaMapper() {
    }

    public static EntregaResponse paraResposta(EntregaEntity entrega) {
        return new EntregaResponse(
                entrega.getId(),
                entrega.getEncomenda().getCodigo(),
                entrega.getTipo(),
                entrega.getEndereco(),
                entrega.getRecebidoPor(),
                entrega.getEntregador().getNome(),
                entrega.getDataEntrega(),
                entrega.getEncomenda().getValorPago()
        );
    }
}
