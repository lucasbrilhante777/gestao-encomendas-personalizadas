package br.edu.uniesp.encomendas.internal.produto.entity;

import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "produtos")
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(name = "preco_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoBase;

    /** Tempo médio de produção de UMA unidade; usado para calcular a ocupação da agenda. */
    @Column(name = "tempo_producao_minutos", nullable = false)
    private Integer tempoProducaoMinutos;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProdutoMaterialEntity> materiais = new ArrayList<>();

    public ProdutoEntity(String nome, String descricao, BigDecimal precoBase, Integer tempoProducaoMinutos) {
        this.nome = nome;
        this.descricao = descricao;
        alterarPrecoBase(precoBase);
        alterarTempoProducao(tempoProducaoMinutos);
        this.ativo = true;
    }

    public void alterarDescricao(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public void alterarPrecoBase(BigDecimal precoBase) {
        if (precoBase == null || precoBase.signum() < 0) {
            throw new RegraNegocioException("O preço base não pode ser negativo.");
        }
        this.precoBase = precoBase;
    }

    public void alterarTempoProducao(Integer tempoProducaoMinutos) {
        if (tempoProducaoMinutos == null || tempoProducaoMinutos <= 0) {
            throw new RegraNegocioException("O tempo de produção deve ser maior que zero.");
        }
        this.tempoProducaoMinutos = tempoProducaoMinutos;
    }

    /** Inclui o material na ficha técnica ou atualiza a quantidade se ele já estiver lá. */
    public void definirMaterial(MaterialEntity material, BigDecimal quantidadePorUnidade) {
        materiais.stream()
                .filter(pm -> pm.getMaterial().getId().equals(material.getId()))
                .findFirst()
                .ifPresentOrElse(
                        pm -> pm.alterarQuantidade(quantidadePorUnidade),
                        () -> materiais.add(new ProdutoMaterialEntity(this, material, quantidadePorUnidade)));
    }

    public void removerMaterial(Long materialId) {
        boolean removido = materiais.removeIf(pm -> pm.getMaterial().getId().equals(materialId));
        if (!removido) {
            throw new RegraNegocioException("O material informado não faz parte da ficha técnica do produto.");
        }
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }
}
