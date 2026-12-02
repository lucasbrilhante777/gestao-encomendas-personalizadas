package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;

public record AcaoEncomendaRequest(
        @NotNull(message = "Informe o colaborador responsável pela ação")
        Long colaboradorId
) {
}
