package br.edu.uniesp.encomendas.internal.pagamento.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Situação financeira de uma encomenda: quanto custa, quanto já foi pago e quanto falta. */
public record ExtratoPagamentoResponse(
        Long encomendaId,
        String codigo,
        String cliente,
        StatusEncomenda status,
        LocalDate dataEntregaPrevista,
        BigDecimal valorFinal,
        BigDecimal valorPago,
        BigDecimal saldoDevedor,
        boolean quitada,
        List<PagamentoResponse> pagamentos
) {
}
