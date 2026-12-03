package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;

/** Identifica quem executou uma ação na encomenda (confirmar, iniciar produção, marcar pronta...). */
public record AcaoEncomendaRequest(
        @NotNull(message = "Informe o colaborador responsável pela ação")
        Long colaboradorId
) {
}
