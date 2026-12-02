package br.edu.uniesp.encomendas.internal.cliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AtualizarClienteRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O telefone é obrigatório")
        @Pattern(regexp = "\\d{10,13}", message = "Informe o telefone apenas com números (DDD + número)")
        String telefone,

        @Email(message = "E-mail inválido")
        @Size(max = 150, message = "O e-mail deve possuir no máximo 150 caracteres")
        String email,

        @Size(max = 500, message = "As observações devem possuir no máximo 500 caracteres")
        String observacoes
) {
}
