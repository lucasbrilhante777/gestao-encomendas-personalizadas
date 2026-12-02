package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Item do "mural da produção": alterações que ainda não foram vistas por quem produz. */
public record AlteracaoPendenteResponse(
        Long encomendaId,
        String codigo,
        StatusEncomenda statusEncomenda,
        LocalDate dataEntregaPrevista,
        Long alteracaoId,
        String descricao,
        String produto,
        String personalizacaoNova,
        boolean geraRetrabalho,
        String registradaPor,
        LocalDateTime dataSolicitacao
) {
}
