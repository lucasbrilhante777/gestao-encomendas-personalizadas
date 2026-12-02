package br.edu.uniesp.encomendas.internal.pagamento.mapper;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.pagamento.dto.ExtratoPagamentoResponse;
import br.edu.uniesp.encomendas.internal.pagamento.dto.PagamentoResponse;
import br.edu.uniesp.encomendas.internal.pagamento.entity.PagamentoEntity;

public final class PagamentoMapper {

    private PagamentoMapper() {
    }

    public static PagamentoResponse paraResposta(PagamentoEntity pagamento) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getValor(),
                pagamento.getTipo(),
                pagamento.getForma(),
                pagamento.getDataPagamento(),
                pagamento.getRecebidoPor().getNome(),
                pagamento.getObservacao()
        );
    }

    public static ExtratoPagamentoResponse paraExtrato(EncomendaEntity encomenda) {
        return new ExtratoPagamentoResponse(
                encomenda.getId(),
                encomenda.getCodigo(),
                encomenda.getCliente().getNome(),
                encomenda.getStatus(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getValorFinal(),
                encomenda.getValorPago(),
                encomenda.getSaldoDevedor(),
                encomenda.isQuitada(),
                encomenda.getPagamentos().stream().map(PagamentoMapper::paraResposta).toList()
        );
    }
}
