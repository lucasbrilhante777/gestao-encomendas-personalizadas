package br.edu.uniesp.encomendas.internal.colaborador.dto;

import br.edu.uniesp.encomendas.internal.colaborador.entity.FuncaoColaborador;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarColaboradorRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String nome,

        @NotNull(message = "A função é obrigatória")
        FuncaoColaborador funcao,

        @Size(max = 20, message = "O telefone deve possuir no máximo 20 caracteres")
        String telefone
) {
}
