package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.CanalAtendimento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CriarEncomendaRequest(
        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "Informe por qual canal o pedido chegou")
        CanalAtendimento canalOrigem,

        @Size(max = 100, message = "A ocasião deve possuir no máximo 100 caracteres")
        String ocasiao,

        @NotNull(message = "A data de entrega é obrigatória")
        @FutureOrPresent(message = "A data de entrega não pode estar no passado")
        LocalDate dataEntregaPrevista,

        @Size(max = 1000, message = "As observações devem possuir no máximo 1000 caracteres")
        String observacoes,

        @NotNull(message = "Informe o colaborador que registrou a encomenda")
        Long colaboradorId,

        @NotEmpty(message = "A encomenda deve ter ao menos um item")
        List<@Valid ItemEncomendaRequest> itens
) {
}
