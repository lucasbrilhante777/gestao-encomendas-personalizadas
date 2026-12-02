package br.edu.uniesp.encomendas.internal.encomenda.entity;

import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "itens_encomenda")
public class ItemEncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encomenda_id", nullable = false)
    private EncomendaEntity encomenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(nullable = false, length = 1000)
    private String personalizacao;

    /** Incrementada a cada alteração, para a produção saber que está olhando a versão mais recente. */
    @Column(name = "versao_personalizacao", nullable = false)
    private Integer versaoPersonalizacao = 1;

    ItemEncomendaEntity(EncomendaEntity encomenda, ProdutoEntity produto, Integer quantidade,
                        BigDecimal precoUnitario, String personalizacao) {
        if (!produto.isAtivo()) {
            throw new RegraNegocioException("O produto " + produto.getNome() + " está inativo.");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new RegraNegocioException("A quantidade do item deve ser maior que zero.");
        }
        if (precoUnitario == null || precoUnitario.signum() < 0) {
            throw new RegraNegocioException("O preço unitário não pode ser negativo.");
        }
        this.encomenda = encomenda;
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.personalizacao = personalizacao;
        this.versaoPersonalizacao = 1;
    }

    /** Só a encomenda altera a personalização, sempre registrando uma AlteracaoEncomenda. */
    void alterarPersonalizacao(String novaPersonalizacao) {
        this.personalizacao = novaPersonalizacao;
        this.versaoPersonalizacao++;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public int getTempoProducaoMinutos() {
        return produto.getTempoProducaoMinutos() * quantidade;
    }
}
