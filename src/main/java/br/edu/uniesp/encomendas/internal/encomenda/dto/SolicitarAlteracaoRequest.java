package br.edu.uniesp.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Mudança pedida pelo cliente. Se itemId for informado, a personalização do item é
 * substituída por novaPersonalizacao; caso contrário é uma observação geral.
 */
public record SolicitarAlteracaoRequest(
        @NotNull(message = "Informe o colaborador que recebeu a alteração")
        Long colaboradorId,

        @NotBlank(message = "Descreva a alteração solicitada")
        @Size(max = 1000, message = "A descrição deve possuir no máximo 1000 caracteres")
        String descricao,

        Long itemId,

        @Size(max = 1000, message = "A personalização deve possuir no máximo 1000 caracteres")
        String novaPersonalizacao
) {
}
