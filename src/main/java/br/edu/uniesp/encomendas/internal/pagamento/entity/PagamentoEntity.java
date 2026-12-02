package br.edu.uniesp.encomendas.internal.pagamento.entity;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pagamento recebido de uma encomenda. É um registro imutável: depois de lançado
 * não é editado, garantindo um histórico confiável de tudo que foi recebido.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "pagamentos")
public class PagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encomenda_id", nullable = false)
    private EncomendaEntity encomenda;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPagamento tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPagamento forma;

    @Column(name = "data_pagamento", nullable = false, updatable = false)
    private LocalDateTime dataPagamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recebido_por_id", nullable = false)
    private ColaboradorEntity recebidoPor;

    @Column(length = 255)
    private String observacao;

    public PagamentoEntity(EncomendaEntity encomenda, BigDecimal valor, TipoPagamento tipo, FormaPagamento forma,
                           ColaboradorEntity recebidoPor, String observacao) {
        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException("O valor do pagamento deve ser maior que zero.");
        }
        this.encomenda = encomenda;
        this.valor = valor;
        this.tipo = tipo;
        this.forma = forma;
        this.recebidoPor = recebidoPor;
        this.observacao = observacao;
        this.dataPagamento = LocalDateTime.now();
    }
}
