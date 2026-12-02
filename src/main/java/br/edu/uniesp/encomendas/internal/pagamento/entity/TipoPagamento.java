package br.edu.uniesp.encomendas.internal.pagamento.entity;

public enum TipoPagamento {
    /** Pagamento antecipado feito para garantir a encomenda. */
    SINAL,
    /** Pagamento de parte do valor restante. */
    PARCIAL,
    /** Pagamento que zera o saldo da encomenda (normalmente na entrega). */
    QUITACAO
}
