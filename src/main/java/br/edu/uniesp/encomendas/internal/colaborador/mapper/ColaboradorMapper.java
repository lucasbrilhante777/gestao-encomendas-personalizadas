package br.edu.uniesp.encomendas.internal.colaborador.mapper;

import br.edu.uniesp.encomendas.internal.colaborador.dto.ColaboradorResumoResponse;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorRequest;
import br.edu.uniesp.encomendas.internal.colaborador.dto.CriarColaboradorResponse;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;

public final class ColaboradorMapper {

    private ColaboradorMapper() {
    }

    public static ColaboradorEntity paraEntidade(CriarColaboradorRequest request) {
        return new ColaboradorEntity(request.nome(), request.funcao(), request.telefone());
    }

    public static CriarColaboradorResponse paraResposta(ColaboradorEntity colaborador) {
        return new CriarColaboradorResponse(colaborador.getId(), colaborador.getNome(), colaborador.getFuncao());
    }

    public static ColaboradorResumoResponse paraResumoResposta(ColaboradorEntity colaborador) {
        return new ColaboradorResumoResponse(
                colaborador.getId(),
                colaborador.getNome(),
                colaborador.getFuncao(),
                colaborador.getTelefone(),
                colaborador.isAtivo()
        );
    }
}
