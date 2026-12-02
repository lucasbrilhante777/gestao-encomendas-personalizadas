package br.edu.uniesp.encomendas.internal.encomenda.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "historico_status_encomenda")
public class HistoricoStatusEncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encomenda_id", nullable = false)
    private EncomendaEntity encomenda;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 30)
    private StatusEncomenda statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 30)
    private StatusEncomenda statusNovo;

    @Column(nullable = false, length = 150)
    private String responsavel;

    @Column(length = 1000)
    private String observacao;

    @Column(name = "data_alteracao", nullable = false, updatable = false)
    private LocalDateTime dataAlteracao;

    HistoricoStatusEncomendaEntity(EncomendaEntity encomenda, StatusEncomenda statusAnterior,
                                   StatusEncomenda statusNovo, String responsavel, String observacao) {
        this.encomenda = encomenda;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.responsavel = responsavel;
        this.observacao = observacao;
        this.dataAlteracao = LocalDateTime.now();
    }
}
