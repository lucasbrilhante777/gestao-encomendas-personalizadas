package br.edu.uniesp.encomendas.internal.cliente.dto;

public record CriarClienteResponse(
        Long id,
        String nome,
        String telefone) {
}
