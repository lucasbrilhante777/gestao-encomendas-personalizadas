package br.edu.uniesp.encomendas.internal.entrega.dto;

import br.edu.uniesp.encomendas.internal.entrega.entity.TipoEntrega;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarEntregaRequest(
        @NotNull(message = "O tipo de entrega é obrigatório")
        TipoEntrega tipo,

        @Size(max = 255, message = "O endereço deve possuir no máximo 255 caracteres")
        String endereco,

        @NotBlank(message = "Informe quem recebeu a encomenda")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String recebidoPor,

        @NotNull(message = "Informe o colaborador que realizou a entrega")
        Long colaboradorId
) {
}
