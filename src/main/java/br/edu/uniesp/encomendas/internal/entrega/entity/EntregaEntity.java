package br.edu.uniesp.encomendas.internal.entrega.entity;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "entregas")
public class EntregaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encomenda_id", nullable = false, unique = true)
    private EncomendaEntity encomenda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEntrega tipo;

    @Column(length = 255)
    private String endereco;

    @Column(name = "recebido_por", nullable = false, length = 150)
    private String recebidoPor;

    @Column(name = "data_entrega", nullable = false, updatable = false)
    private LocalDateTime dataEntrega;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entregador_id", nullable = false)
    private ColaboradorEntity entregador;

    public EntregaEntity(EncomendaEntity encomenda, TipoEntrega tipo, String endereco,
                         String recebidoPor, ColaboradorEntity entregador) {
        if (tipo == TipoEntrega.ENTREGA_NO_ENDERECO && (endereco == null || endereco.isBlank())) {
            throw new RegraNegocioException("Informe o endereço para entregas no endereço do cliente.");
        }
        this.encomenda = encomenda;
        this.tipo = tipo;
        this.endereco = endereco;
        this.recebidoPor = recebidoPor;
        this.entregador = entregador;
        this.dataEntrega = LocalDateTime.now();
    }
}
