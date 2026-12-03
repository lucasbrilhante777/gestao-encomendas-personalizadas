package br.edu.uniesp.encomendas.internal.cliente.dto;

public record ClienteResumoResponse(
        Long id,
        String nome,
        String telefone,
        String email,
        String observacoes,
        boolean ativo
) {
}
