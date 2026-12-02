package br.edu.uniesp.encomendas.internal.encomenda.entity;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.entrega.entity.EntregaEntity;
import br.edu.uniesp.encomendas.internal.entrega.entity.TipoEntrega;
import br.edu.uniesp.encomendas.internal.material.entity.MaterialEntity;
import br.edu.uniesp.encomendas.internal.pagamento.entity.FormaPagamento;
import br.edu.uniesp.encomendas.internal.pagamento.entity.PagamentoEntity;
import br.edu.uniesp.encomendas.internal.pagamento.entity.TipoPagamento;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoMaterialEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Raiz do agregado "encomenda". Toda mudança de situação passa por aqui, o que garante
 * uma fonte única de verdade sobre o pedido: itens, alterações, pagamentos e entrega.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "encomendas")
public class EncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Enumerated(EnumType.STRING)
    @Column(name = "canal_origem", nullable = false, length = 20)
    private CanalAtendimento canalOrigem;

    @Column(length = 100)
    private String ocasiao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusEncomenda status = StatusEncomenda.RECEBIDA;

    @Column(name = "data_pedido", nullable = false, updatable = false)
    private LocalDateTime dataPedido;

    @Column(name = "data_entrega_prevista", nullable = false)
    private LocalDate dataEntregaPrevista;

    @Column(name = "valor_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDesconto = BigDecimal.ZERO;

    @Column(name = "motivo_desconto", length = 255)
    private String motivoDesconto;

    /** Custo dos materiais consumidos, apurado quando a produção é iniciada. */
    @Column(name = "custo_materiais", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoMateriais = BigDecimal.ZERO;

    @Column(length = 1000)
    private String observacoes;

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemEncomendaEntity> itens = new ArrayList<>();

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataSolicitacao ASC")
    private List<AlteracaoEncomendaEntity> alteracoes = new ArrayList<>();

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataAlteracao ASC")
    private List<HistoricoStatusEncomendaEntity> historico = new ArrayList<>();

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL)
    @OrderBy("dataPagamento ASC")
    private List<PagamentoEntity> pagamentos = new ArrayList<>();

    @OneToOne(mappedBy = "encomenda", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private EntregaEntity entrega;

    @ManyToMany
    @JoinTable(name = "encomenda_responsaveis",
            joinColumns = @JoinColumn(name = "encomenda_id"),
            inverseJoinColumns = @JoinColumn(name = "colaborador_id"))
    private Set<ColaboradorEntity> responsaveis = new HashSet<>();

    public EncomendaEntity(String codigo, ClienteEntity cliente, CanalAtendimento canalOrigem, String ocasiao,
                           LocalDate dataEntregaPrevista, String observacoes, String responsavel) {
        if (!cliente.isAtivo()) {
            throw new RegraNegocioException("Não é permitido registrar encomenda para um cliente inativo.");
        }
        validarDataEntrega(dataEntregaPrevista);
        this.codigo = codigo;
        this.cliente = cliente;
        this.canalOrigem = canalOrigem;
        this.ocasiao = ocasiao;
        this.dataEntregaPrevista = dataEntregaPrevista;
        this.observacoes = observacoes;
        this.status = StatusEncomenda.RECEBIDA;
        this.dataPedido = LocalDateTime.now();
        adicionarHistorico(null, StatusEncomenda.RECEBIDA, responsavel,
                "Encomenda registrada via " + canalOrigem + ".");
    }

    // ------------------------------------------------------------------ itens

    public ItemEncomendaEntity adicionarItem(ProdutoEntity produto, Integer quantidade,
                                             BigDecimal precoUnitario, String personalizacao) {
        if (this.status != StatusEncomenda.RECEBIDA && this.status != StatusEncomenda.CONFIRMADA) {
            throw new RegraNegocioException("Itens só podem ser incluídos antes do início da produção.");
        }
        ItemEncomendaEntity item = new ItemEncomendaEntity(this, produto, quantidade, precoUnitario, personalizacao);
        this.itens.add(item);
        return item;
    }

    public void removerItem(Long itemId) {
        if (this.status != StatusEncomenda.RECEBIDA) {
            throw new RegraNegocioException("Itens só podem ser removidos enquanto a encomenda não foi confirmada.");
        }
        ItemEncomendaEntity item = buscarItem(itemId);
        this.itens.remove(item);
    }

    // ------------------------------------------------------------- alterações

    /**
     * Registra uma mudança pedida pelo cliente. Se envolver um item, a personalização é atualizada
     * na hora (nunca fica só no celular do atendente) e a produção precisa confirmar ciência.
     */
    public AlteracaoEncomendaEntity solicitarAlteracao(String descricao, Long itemId, String novaPersonalizacao,
                                                       ColaboradorEntity registradaPor) {
        if (!StatusEncomenda.EM_ANDAMENTO.contains(this.status)) {
            throw new RegraNegocioException("Não é possível alterar uma encomenda " + this.status + ".");
        }
        ItemEncomendaEntity item = null;
        String personalizacaoAnterior = null;
        if (itemId != null) {
            if (novaPersonalizacao == null || novaPersonalizacao.isBlank()) {
                throw new RegraNegocioException("Informe a nova personalização do item.");
            }
            item = buscarItem(itemId);
            personalizacaoAnterior = item.getPersonalizacao();
            item.alterarPersonalizacao(novaPersonalizacao);
        }

        boolean geraRetrabalho = this.status == StatusEncomenda.EM_PRODUCAO || this.status == StatusEncomenda.PRONTA;
        AlteracaoEncomendaEntity alteracao = new AlteracaoEncomendaEntity(this, item, descricao,
                personalizacaoAnterior, novaPersonalizacao, geraRetrabalho, registradaPor);
        this.alteracoes.add(alteracao);

        if (this.status == StatusEncomenda.PRONTA) {
            alterarStatus(StatusEncomenda.EM_PRODUCAO, registradaPor.getNome(),
                    "Encomenda voltou para produção por alteração do cliente: " + descricao);
        } else {
            adicionarHistorico(this.status, this.status, registradaPor.getNome(),
                    "Alteração registrada: " + descricao);
        }
        return alteracao;
    }

    public void confirmarCienciaAlteracao(Long alteracaoId, ColaboradorEntity colaborador) {
        AlteracaoEncomendaEntity alteracao = this.alteracoes.stream()
                .filter(a -> a.getId().equals(alteracaoId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("A alteração informada não pertence a esta encomenda."));
        alteracao.confirmarCiencia(colaborador);
    }

    public boolean possuiAlteracaoPendente() {
        return this.alteracoes.stream().anyMatch(AlteracaoEncomendaEntity::isPendente);
    }

    public void alterarDataEntrega(LocalDate novaData, String responsavel) {
        if (this.status.isFinalizada()) {
            throw new RegraNegocioException("Não é possível alterar a data de uma encomenda finalizada.");
        }
        validarDataEntrega(novaData);
        LocalDate anterior = this.dataEntregaPrevista;
        this.dataEntregaPrevista = novaData;
        adicionarHistorico(this.status, this.status, responsavel,
                "Data de entrega alterada de " + anterior + " para " + novaData + ".");
    }

    // ---------------------------------------------------------- fluxo de status

    public void confirmar(String responsavel) {
        if (this.status != StatusEncomenda.RECEBIDA) {
            throw new RegraNegocioException("Somente encomendas recebidas podem ser confirmadas.");
        }
        if (this.itens.isEmpty()) {
            throw new RegraNegocioException("A encomenda precisa ter ao menos um item para ser confirmada.");
        }
        alterarStatus(StatusEncomenda.CONFIRMADA, responsavel, "Encomenda confirmada com o cliente.");
    }

    /** Verifica se a produção pode começar (status e alterações) antes mesmo de checar materiais. */
    public void validarInicioProducao() {
        if (this.status != StatusEncomenda.CONFIRMADA && this.status != StatusEncomenda.AGUARDANDO_MATERIAL) {
            throw new RegraNegocioException("A produção só pode ser iniciada em encomendas confirmadas ou aguardando material.");
        }
        validarSemAlteracaoPendente();
    }

    public void iniciarProducao(BigDecimal custoMateriais, String responsavel) {
        validarInicioProducao();
        this.custoMateriais = custoMateriais;
        alterarStatus(StatusEncomenda.EM_PRODUCAO, responsavel, "Produção iniciada. Materiais baixados do estoque.");
    }

    public void aguardarMaterial(String materiaisFaltantes, String responsavel) {
        if (this.status != StatusEncomenda.CONFIRMADA && this.status != StatusEncomenda.AGUARDANDO_MATERIAL) {
            throw new RegraNegocioException("Somente encomendas confirmadas podem aguardar material.");
        }
        alterarStatus(StatusEncomenda.AGUARDANDO_MATERIAL, responsavel, "Materiais em falta: " + materiaisFaltantes);
    }

    public void marcarComoPronta(String responsavel) {
        if (this.status != StatusEncomenda.EM_PRODUCAO) {
            throw new RegraNegocioException("Somente encomendas em produção podem ser marcadas como prontas.");
        }
        validarSemAlteracaoPendente();
        alterarStatus(StatusEncomenda.PRONTA, responsavel, "Produção concluída.");
    }

    public void cancelar(String motivo, String responsavel) {
        if (this.status.isFinalizada()) {
            throw new RegraNegocioException("Não é possível cancelar uma encomenda já " + this.status + ".");
        }
        String observacao = "Encomenda cancelada: " + motivo;
        if (getValorPago().signum() > 0) {
            observacao += " | Valor já pago pelo cliente: R$ " + getValorPago();
        }
        alterarStatus(StatusEncomenda.CANCELADA, responsavel, observacao);
    }

    // ----------------------------------------------------- pagamentos/entrega

    public PagamentoEntity registrarPagamento(BigDecimal valor, TipoPagamento tipo, FormaPagamento forma,
                                              ColaboradorEntity recebidoPor, String observacao) {
        if (this.status.isFinalizada()) {
            throw new RegraNegocioException("Não é possível registrar pagamento em encomenda " + this.status + ".");
        }
        if (this.itens.isEmpty()) {
            throw new RegraNegocioException("A encomenda ainda não possui itens para cobrança.");
        }
        BigDecimal saldo = getSaldoDevedor();
        if (valor.compareTo(saldo) > 0) {
            throw new RegraNegocioException("O valor informado (R$ " + valor + ") é maior que o saldo devedor (R$ " + saldo + ").");
        }
        if (tipo == TipoPagamento.SINAL && !this.pagamentos.isEmpty()) {
            throw new RegraNegocioException("O sinal só pode ser o primeiro pagamento da encomenda.");
        }
        if (tipo == TipoPagamento.QUITACAO && valor.compareTo(saldo) != 0) {
            throw new RegraNegocioException("A quitação deve ser exatamente o saldo devedor (R$ " + saldo + ").");
        }
        PagamentoEntity pagamento = new PagamentoEntity(this, valor, tipo, forma, recebidoPor, observacao);
        this.pagamentos.add(pagamento);
        return pagamento;
    }

    public void aplicarDesconto(BigDecimal valor, String motivo, String responsavel) {
        if (this.status.isFinalizada()) {
            throw new RegraNegocioException("Não é possível conceder desconto em encomenda finalizada.");
        }
        if (valor == null || valor.signum() < 0) {
            throw new RegraNegocioException("O desconto não pode ser negativo.");
        }
        if (getValorItens().subtract(valor).compareTo(getValorPago()) < 0) {
            throw new RegraNegocioException("O desconto deixaria o valor final menor do que o já pago pelo cliente.");
        }
        this.valorDesconto = valor;
        this.motivoDesconto = motivo;
        adicionarHistorico(this.status, this.status, responsavel, "Desconto de R$ " + valor + " concedido: " + motivo);
    }

    /** Regra central do problema de pagamentos: nada é entregue sem o saldo zerado. */
    public EntregaEntity registrarEntrega(TipoEntrega tipo, String endereco, String recebidoPor,
                                          ColaboradorEntity entregador) {
        if (this.status != StatusEncomenda.PRONTA) {
            throw new RegraNegocioException("Somente encomendas prontas podem ser entregues.");
        }
        if (!isQuitada()) {
            throw new RegraNegocioException("Entrega bloqueada: a encomenda possui saldo devedor de R$ "
                    + getSaldoDevedor() + ". Registre o pagamento antes de entregar.");
        }
        this.entrega = new EntregaEntity(this, tipo, endereco, recebidoPor, entregador);
        alterarStatus(StatusEncomenda.ENTREGUE, entregador.getNome(), "Entregue para " + recebidoPor + ".");
        return this.entrega;
    }

    // ------------------------------------------------------------ responsáveis

    public void atribuirResponsavel(ColaboradorEntity colaborador) {
        if (!colaborador.isAtivo()) {
            throw new RegraNegocioException("Somente colaboradores ativos podem ser responsáveis por encomendas.");
        }
        this.responsaveis.add(colaborador);
        colaborador.getEncomendas().add(this);
    }

    public void removerResponsavel(ColaboradorEntity colaborador) {
        this.responsaveis.remove(colaborador);
        colaborador.getEncomendas().remove(this);
    }

    // ---------------------------------------------------------------- cálculos

    public BigDecimal getValorItens() {
        return itens.stream().map(ItemEncomendaEntity::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getValorFinal() {
        return getValorItens().subtract(valorDesconto);
    }

    public BigDecimal getValorPago() {
        return pagamentos.stream().map(PagamentoEntity::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getSaldoDevedor() {
        return getValorFinal().subtract(getValorPago());
    }

    public boolean isQuitada() {
        return getSaldoDevedor().signum() <= 0;
    }

    public BigDecimal getMargem() {
        return getValorFinal().subtract(custoMateriais);
    }

    public int getTempoProducaoMinutos() {
        return itens.stream().mapToInt(ItemEncomendaEntity::getTempoProducaoMinutos).sum();
    }

    public long getQuantidadeRetrabalhos() {
        return alteracoes.stream().filter(AlteracaoEncomendaEntity::isGeraRetrabalho).count();
    }

    /** Soma, por material, quanto será consumido para produzir todos os itens da encomenda. */
    public Map<MaterialEntity, BigDecimal> calcularNecessidadeMateriais() {
        Map<MaterialEntity, BigDecimal> necessidade = new LinkedHashMap<>();
        for (ItemEncomendaEntity item : itens) {
            for (ProdutoMaterialEntity pm : item.getProduto().getMateriais()) {
                BigDecimal quantidade = pm.getQuantidade().multiply(BigDecimal.valueOf(item.getQuantidade()));
                necessidade.merge(pm.getMaterial(), quantidade, BigDecimal::add);
            }
        }
        return necessidade;
    }

    /** Lista do que impede a encomenda de seguir normalmente — usada pelo atendimento. */
    public List<String> listarPendencias(int diasAlertaPrazo) {
        List<String> pendencias = new ArrayList<>();
        if (this.status.isFinalizada()) {
            return pendencias;
        }
        long alteracoesPendentes = alteracoes.stream().filter(AlteracaoEncomendaEntity::isPendente).count();
        if (alteracoesPendentes > 0) {
            pendencias.add(alteracoesPendentes + " alteração(ões) aguardando ciência da produção");
        }
        if (this.status == StatusEncomenda.AGUARDANDO_MATERIAL) {
            pendencias.add("Produção parada aguardando material");
        }
        if (this.status == StatusEncomenda.RECEBIDA) {
            pendencias.add("Encomenda ainda não confirmada com o cliente");
        }
        if (!isQuitada()) {
            pendencias.add("Saldo a receber: R$ " + getSaldoDevedor());
        }
        LocalDate hoje = LocalDate.now();
        if (this.dataEntregaPrevista.isBefore(hoje)) {
            pendencias.add("Prazo de entrega vencido em " + this.dataEntregaPrevista);
        } else if (this.status != StatusEncomenda.PRONTA
                && !this.dataEntregaPrevista.isAfter(hoje.plusDays(diasAlertaPrazo))) {
            pendencias.add("Entrega próxima (" + this.dataEntregaPrevista + ") e encomenda ainda não está pronta");
        }
        return pendencias;
    }

    // ---------------------------------------------------------------- internos

    private ItemEncomendaEntity buscarItem(Long itemId) {
        return this.itens.stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("O item informado não pertence a esta encomenda."));
    }

    private void validarSemAlteracaoPendente() {
        if (possuiAlteracaoPendente()) {
            throw new RegraNegocioException("Existem alterações do cliente que a produção ainda não confirmou ciência.");
        }
    }

    private static void validarDataEntrega(LocalDate data) {
        if (data == null || data.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data de entrega não pode estar no passado.");
        }
    }

    private void alterarStatus(StatusEncomenda novoStatus, String responsavel, String observacao) {
        StatusEncomenda anterior = this.status;
        this.status = novoStatus;
        adicionarHistorico(anterior, novoStatus, responsavel, observacao);
    }

    private void adicionarHistorico(StatusEncomenda anterior, StatusEncomenda novo, String responsavel, String observacao) {
        this.historico.add(new HistoricoStatusEncomendaEntity(this, anterior, novo, responsavel, observacao));
    }
}
