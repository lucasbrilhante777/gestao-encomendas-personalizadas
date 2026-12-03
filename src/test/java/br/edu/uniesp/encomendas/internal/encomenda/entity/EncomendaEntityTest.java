package br.edu.uniesp.encomendas.internal.encomenda.entity;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.colaborador.entity.FuncaoColaborador;
import br.edu.uniesp.encomendas.internal.entrega.entity.TipoEntrega;
import br.edu.uniesp.encomendas.internal.pagamento.entity.FormaPagamento;
import br.edu.uniesp.encomendas.internal.pagamento.entity.TipoPagamento;
import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Testes das regras de negócio da encomenda, sem banco de dados. */
class EncomendaEntityTest {

    private ColaboradorEntity atendente;
    private ColaboradorEntity producao;
    private EncomendaEntity encomenda;

    @BeforeEach
    void setUp() {
        atendente = new ColaboradorEntity("Ana", FuncaoColaborador.ATENDIMENTO, null);
        producao = new ColaboradorEntity("Bruno", FuncaoColaborador.PRODUCAO, null);
        ClienteEntity cliente = new ClienteEntity("Maria", "83988880001", null, null);
        ProdutoEntity caneca = new ProdutoEntity("Caneca", null, new BigDecimal("35.00"), 20);

        encomenda = new EncomendaEntity("ENC-TESTE", cliente, CanalAtendimento.WHATSAPP, "Aniversário",
                LocalDate.now().plusDays(5), null, atendente.getNome());
        encomenda.adicionarItem(caneca, 10, caneca.getPrecoBase(), "Nome: Maria, tema floral");
    }

    @Test
    void deveCalcularValorESaldo() {
        encomenda.registrarPagamento(new BigDecimal("150.00"), TipoPagamento.SINAL, FormaPagamento.PIX, atendente, null);

        assertThat(encomenda.getValorFinal()).isEqualByComparingTo("350.00");
        assertThat(encomenda.getSaldoDevedor()).isEqualByComparingTo("200.00");
        assertThat(encomenda.getTempoProducaoMinutos()).isEqualTo(200);
    }

    @Test
    void naoDeveAceitarPagamentoMaiorQueOSaldo() {
        assertThatThrownBy(() -> encomenda.registrarPagamento(new BigDecimal("400.00"), TipoPagamento.PARCIAL,
                FormaPagamento.PIX, atendente, null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("saldo devedor");
    }

    @Test
    void alteracaoPendenteDeveBloquearInicioDaProducao() {
        encomenda.confirmar(atendente.getNome());
        encomenda.solicitarAlteracao("Cliente trocou o tema para azul", null, null, atendente);

        assertThat(encomenda.possuiAlteracaoPendente()).isTrue();
        assertThatThrownBy(() -> encomenda.iniciarProducao(BigDecimal.ZERO, producao.getNome()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ciência");
    }

    @Test
    void alteracaoDuranteProducaoDeveContarComoRetrabalho() {
        encomenda.confirmar(atendente.getNome());
        encomenda.iniciarProducao(BigDecimal.TEN, producao.getNome());
        encomenda.solicitarAlteracao("Mudou a frase", null, null, atendente);

        assertThat(encomenda.getQuantidadeRetrabalhos()).isEqualTo(1);
        assertThatThrownBy(() -> encomenda.marcarComoPronta(producao.getNome()))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoDeveEntregarComSaldoDevedor() {
        encomenda.confirmar(atendente.getNome());
        encomenda.iniciarProducao(BigDecimal.TEN, producao.getNome());
        encomenda.marcarComoPronta(producao.getNome());

        assertThatThrownBy(() -> encomenda.registrarEntrega(TipoEntrega.RETIRADA_NA_LOJA, null, "Maria", atendente))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("saldo devedor");
    }

    @Test
    void deveEntregarQuandoQuitada() {
        encomenda.confirmar(atendente.getNome());
        encomenda.iniciarProducao(BigDecimal.TEN, producao.getNome());
        encomenda.marcarComoPronta(producao.getNome());
        encomenda.registrarPagamento(new BigDecimal("350.00"), TipoPagamento.QUITACAO, FormaPagamento.DINHEIRO,
                atendente, null);

        encomenda.registrarEntrega(TipoEntrega.RETIRADA_NA_LOJA, null, "Maria", atendente);

        assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.ENTREGUE);
        assertThat(encomenda.getEntrega()).isNotNull();
        assertThat(encomenda.getHistorico()).hasSize(5);
    }
}
