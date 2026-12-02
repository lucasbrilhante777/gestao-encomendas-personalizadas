package br.edu.uniesp.encomendas.internal.material.entity;

import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "materiais")
public class MaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_medida", nullable = false, length = 20)
    private UnidadeMedida unidadeMedida;

    @Column(name = "quantidade_estoque", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;

    @Column(name = "estoque_minimo", nullable = false, precision = 12, scale = 3)
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Column(name = "custo_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoUnitario = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean ativo = true;

    public MaterialEntity(String nome, UnidadeMedida unidadeMedida, BigDecimal estoqueMinimo, BigDecimal custoUnitario) {
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.estoqueMinimo = estoqueMinimo;
        this.custoUnitario = custoUnitario;
        this.quantidadeEstoque = BigDecimal.ZERO;
        this.ativo = true;
    }

    /**
     * Registra a chegada de uma compra. O custo unitário passa a ser a média ponderada
     * entre o estoque atual e o que foi comprado, para o cálculo de custo das encomendas.
     */
    public void registrarEntrada(BigDecimal quantidade, BigDecimal custoUnitarioCompra) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade de entrada deve ser maior que zero.");
        }
        BigDecimal valorAtual = this.quantidadeEstoque.multiply(this.custoUnitario);
        BigDecimal valorCompra = quantidade.multiply(custoUnitarioCompra);
        BigDecimal novaQuantidade = this.quantidadeEstoque.add(quantidade);

        this.custoUnitario = valorAtual.add(valorCompra).divide(novaQuantidade, 2, RoundingMode.HALF_UP);
        this.quantidadeEstoque = novaQuantidade;
    }

    public boolean possuiQuantidade(BigDecimal quantidade) {
        return this.quantidadeEstoque.compareTo(quantidade) >= 0;
    }

    public void consumir(BigDecimal quantidade) {
        if (!possuiQuantidade(quantidade)) {
            throw new RegraNegocioException("Estoque insuficiente do material " + this.nome + ".");
        }
        this.quantidadeEstoque = this.quantidadeEstoque.subtract(quantidade);
    }

    public void ajustarEstoque(BigDecimal quantidadeContada) {
        if (quantidadeContada == null || quantidadeContada.signum() < 0) {
            throw new RegraNegocioException("A quantidade em estoque não pode ser negativa.");
        }
        this.quantidadeEstoque = quantidadeContada;
    }

    public boolean estaAbaixoDoMinimo() {
        return this.quantidadeEstoque.compareTo(this.estoqueMinimo) < 0;
    }

    public void alterarNome(String nome) {
        this.nome = nome;
    }

    public void alterarEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }
}
