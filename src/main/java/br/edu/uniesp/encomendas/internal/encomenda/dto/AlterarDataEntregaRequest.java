package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AlterarDataEntregaRequest(
        @NotNull(message = "Informe o colaborador responsável pela ação")
        Long colaboradorId,

        @NotNull(message = "A nova data é obrigatória")
        @FutureOrPresent(message = "A data de entrega não pode estar no passado")
        LocalDate novaData
) {
}
