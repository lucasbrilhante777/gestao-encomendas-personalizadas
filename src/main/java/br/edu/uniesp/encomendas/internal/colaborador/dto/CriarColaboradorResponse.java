package br.edu.uniesp.encomendas.internal.colaborador.dto;

import br.edu.uniesp.encomendas.internal.colaborador.entity.FuncaoColaborador;

public record CriarColaboradorResponse(
        Long id,
        String nome,
        FuncaoColaborador funcao) {
}
