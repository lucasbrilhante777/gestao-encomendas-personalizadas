package br.edu.uniesp.encomendas.internal.pagamento.dto;

import br.edu.uniesp.encomendas.internal.pagamento.entity.FormaPagamento;
import br.edu.uniesp.encomendas.internal.pagamento.entity.TipoPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        BigDecimal valor,
        TipoPagamento tipo,
        FormaPagamento forma,
        LocalDateTime dataPagamento,
        String recebidoPor,
        String observacao
) {
}
