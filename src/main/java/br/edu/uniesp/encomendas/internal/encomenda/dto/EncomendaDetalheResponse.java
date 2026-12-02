package br.edu.uniesp.encomendas.internal.encomenda.dto;

import br.edu.uniesp.encomendas.internal.encomenda.entity.CanalAtendimento;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusAlteracao;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Visão completa da encomenda: a "fonte única" que atendimento, produção e proprietário consultam. */
public record EncomendaDetalheResponse(
        Long id,
        String codigo,
        Long clienteId,
        String cliente,
        String telefoneCliente,
        CanalAtendimento canalOrigem,
        String ocasiao,
        StatusEncomenda status,
        LocalDateTime dataPedido,
        LocalDate dataEntregaPrevista,
        String observacoes,
        int tempoProducaoMinutos,
        Financeiro financeiro,
        List<Item> itens,
        List<Alteracao> alteracoes,
        List<String> responsaveis,
        List<Historico> historico
) {

    public record Financeiro(
            BigDecimal valorItens,
            BigDecimal valorDesconto,
            String motivoDesconto,
            BigDecimal valorFinal,
            BigDecimal valorPago,
            BigDecimal saldoDevedor,
            BigDecimal custoMateriais,
            BigDecimal margem
    ) {
    }

    public record Item(
            Long id,
            Long produtoId,
            String produto,
            Integer quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal,
            String personalizacao,
            Integer versaoPersonalizacao
    ) {
    }

    public record Alteracao(
            Long id,
            Long itemId,
            String descricao,
            String personalizacaoAnterior,
            String personalizacaoNova,
            StatusAlteracao status,
            boolean geraRetrabalho,
            String registradaPor,
            LocalDateTime dataSolicitacao,
            String cienciaPor,
            LocalDateTime dataCiencia
    ) {
    }

    public record Historico(
            StatusEncomenda statusAnterior,
            StatusEncomenda statusNovo,
            String responsavel,
            String observacao,
            LocalDateTime dataAlteracao
    ) {
    }
}
