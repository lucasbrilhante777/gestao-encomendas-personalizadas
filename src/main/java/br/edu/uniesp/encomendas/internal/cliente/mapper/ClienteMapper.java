package br.edu.uniesp.encomendas.internal.cliente.mapper;

import br.edu.uniesp.encomendas.internal.cliente.dto.ClienteResumoResponse;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteResponse;
import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteEntity paraEntidade(CriarClienteRequest request) {
        return new ClienteEntity(request.nome(), request.telefone(), request.email(), request.observacoes());
    }

    public static CriarClienteResponse paraResposta(ClienteEntity cliente) {
        return new CriarClienteResponse(cliente.getId(), cliente.getNome(), cliente.getTelefone());
    }

    public static ClienteResumoResponse paraResumoResposta(ClienteEntity cliente) {
        return new ClienteResumoResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getObservacoes(),
                cliente.isAtivo()
        );
    }
}
