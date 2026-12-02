package br.edu.uniesp.encomendas.internal.encomenda.entity;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Registro de uma mudança pedida pelo cliente depois que a encomenda foi aberta.
 * Enquanto a produção não confirmar ciência, a encomenda não avança na produção.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "alteracoes_encomenda")
public class AlteracaoEncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encomenda_id", nullable = false)
    private EncomendaEntity encomenda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private ItemEncomendaEntity item;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Column(name = "personalizacao_anterior", length = 1000)
    private String personalizacaoAnterior;

    @Column(name = "personalizacao_nova", length = 1000)
    private String personalizacaoNova;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusAlteracao status = StatusAlteracao.PENDENTE_CIENCIA;

    /** Verdadeiro quando a alteração chegou com a produção já iniciada (custo de retrabalho). */
    @Column(name = "gera_retrabalho", nullable = false)
    private boolean geraRetrabalho;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registrada_por_id", nullable = false)
    private ColaboradorEntity registradaPor;

    @Column(name = "data_solicitacao", nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciencia_por_id")
    private ColaboradorEntity cienciaPor;

    @Column(name = "data_ciencia")
    private LocalDateTime dataCiencia;

    AlteracaoEncomendaEntity(EncomendaEntity encomenda, ItemEncomendaEntity item, String descricao,
                             String personalizacaoAnterior, String personalizacaoNova,
                             boolean geraRetrabalho, ColaboradorEntity registradaPor) {
        this.encomenda = encomenda;
        this.item = item;
        this.descricao = descricao;
        this.personalizacaoAnterior = personalizacaoAnterior;
        this.personalizacaoNova = personalizacaoNova;
        this.geraRetrabalho = geraRetrabalho;
        this.registradaPor = registradaPor;
        this.status = StatusAlteracao.PENDENTE_CIENCIA;
        this.dataSolicitacao = LocalDateTime.now();
    }

    void confirmarCiencia(ColaboradorEntity colaborador) {
        if (this.status == StatusAlteracao.CIENTE) {
            throw new RegraNegocioException("A ciência desta alteração já foi confirmada.");
        }
        if (!colaborador.atuaNaProducao()) {
            throw new RegraNegocioException("Somente colaboradores da produção podem confirmar ciência de alterações.");
        }
        this.cienciaPor = colaborador;
        this.dataCiencia = LocalDateTime.now();
        this.status = StatusAlteracao.CIENTE;
    }

    public boolean isPendente() {
        return this.status == StatusAlteracao.PENDENTE_CIENCIA;
    }
}
