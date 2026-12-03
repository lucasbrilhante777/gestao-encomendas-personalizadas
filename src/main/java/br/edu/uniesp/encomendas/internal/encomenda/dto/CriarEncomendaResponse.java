package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CriarEncomendaResponse(
        Long id,
        String codigo,
        StatusEncomenda status,
        LocalDate dataEntregaPrevista,
        BigDecimal valorTotal) {
}
