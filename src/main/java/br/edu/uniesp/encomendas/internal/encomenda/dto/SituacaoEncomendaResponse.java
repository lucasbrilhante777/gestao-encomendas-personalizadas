package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Resposta rápida para o atendente quando o cliente pergunta "minha encomenda fica pronta na data?".
 */
public record SituacaoEncomendaResponse(
        String codigo,
        String cliente,
        StatusEncomenda status,
        LocalDate dataEntregaPrevista,
        long diasParaEntrega,
        BigDecimal saldoDevedor,
        List<String> pendencias,
        String ultimaAtualizacao,
        LocalDateTime dataUltimaAtualizacao
) {
}
