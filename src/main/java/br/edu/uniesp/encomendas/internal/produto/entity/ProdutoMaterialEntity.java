package br.edu.uniesp.encomendas.internal.produto.entity;

import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Item da ficha técnica do produto: quanto de um material é gasto para produzir uma unidade.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "produto_materiais")
public class ProdutoMaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialEntity material;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    public ProdutoMaterialEntity(ProdutoEntity produto, MaterialEntity material, BigDecimal quantidade) {
        this.produto = produto;
        this.material = material;
        alterarQuantidade(quantidade);
    }

    public void alterarQuantidade(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade de material por unidade deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }
}
