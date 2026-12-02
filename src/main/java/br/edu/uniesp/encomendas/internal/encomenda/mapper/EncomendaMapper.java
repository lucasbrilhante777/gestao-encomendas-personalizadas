package br.edu.uniesp.encomendas.internal.encomenda.mapper;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.encomenda.dto.*;
import br.edu.uniesp.encomendas.internal.encomenda.entity.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

public final class EncomendaMapper {

    private EncomendaMapper() {
    }

    public static EncomendaEntity paraEntidade(CriarEncomendaRequest request, String codigo,
                                               ClienteEntity cliente, ColaboradorEntity colaborador) {
        return new EncomendaEntity(codigo, cliente, request.canalOrigem(), request.ocasiao(),
                request.dataEntregaPrevista(), request.observacoes(), colaborador.getNome());
    }

    public static CriarEncomendaResponse paraResposta(EncomendaEntity encomenda) {
        return new CriarEncomendaResponse(encomenda.getId(), encomenda.getCodigo(), encomenda.getStatus(),
                encomenda.getDataEntregaPrevista(), encomenda.getValorFinal());
    }

    public static EncomendaResumoResponse paraResumoResposta(EncomendaEntity encomenda) {
        return new EncomendaResumoResponse(
                encomenda.getId(),
                encomenda.getCodigo(),
                encomenda.getCliente().getNome(),
                encomenda.getCanalOrigem(),
                encomenda.getStatus(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getValorFinal(),
                encomenda.getSaldoDevedor(),
                encomenda.possuiAlteracaoPendente()
        );
    }

    public static EncomendaDetalheResponse paraDetalheResposta(EncomendaEntity encomenda) {
        return new EncomendaDetalheResponse(
                encomenda.getId(),
                encomenda.getCodigo(),
                encomenda.getCliente().getId(),
                encomenda.getCliente().getNome(),
                encomenda.getCliente().getTelefone(),
                encomenda.getCanalOrigem(),
                encomenda.getOcasiao(),
                encomenda.getStatus(),
                encomenda.getDataPedido(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getObservacoes(),
                encomenda.getTempoProducaoMinutos(),
                new EncomendaDetalheResponse.Financeiro(
                        encomenda.getValorItens(),
                        encomenda.getValorDesconto(),
                        encomenda.getMotivoDesconto(),
                        encomenda.getValorFinal(),
                        encomenda.getValorPago(),
                        encomenda.getSaldoDevedor(),
                        encomenda.getCustoMateriais(),
                        encomenda.getMargem()),
                encomenda.getItens().stream().map(EncomendaMapper::paraItem).toList(),
                encomenda.getAlteracoes().stream().map(EncomendaMapper::paraAlteracao).toList(),
                encomenda.getResponsaveis().stream().map(ColaboradorEntity::getNome).sorted().toList(),
                encomenda.getHistorico().stream().map(EncomendaMapper::paraHistorico).toList()
        );
    }

    public static SituacaoEncomendaResponse paraSituacao(EncomendaEntity encomenda, int diasAlertaPrazo) {
        HistoricoStatusEncomendaEntity ultimo = encomenda.getHistorico().stream()
                .max(Comparator.comparing(HistoricoStatusEncomendaEntity::getDataAlteracao))
                .orElse(null);
        return new SituacaoEncomendaResponse(
                encomenda.getCodigo(),
                encomenda.getCliente().getNome(),
                encomenda.getStatus(),
                encomenda.getDataEntregaPrevista(),
                ChronoUnit.DAYS.between(LocalDate.now(), encomenda.getDataEntregaPrevista()),
                encomenda.getSaldoDevedor(),
                encomenda.listarPendencias(diasAlertaPrazo),
                ultimo != null ? ultimo.getObservacao() : null,
                ultimo != null ? ultimo.getDataAlteracao() : null
        );
    }

    public static RentabilidadeResponse paraRentabilidade(EncomendaEntity encomenda) {
        BigDecimal valorFinal = encomenda.getValorFinal();
        BigDecimal margemPercentual = valorFinal.signum() == 0 ? BigDecimal.ZERO
                : encomenda.getMargem().multiply(BigDecimal.valueOf(100)).divide(valorFinal, 1, RoundingMode.HALF_UP);
        return new RentabilidadeResponse(
                encomenda.getCodigo(),
                encomenda.getCliente().getNome(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getValorItens(),
                encomenda.getValorDesconto(),
                valorFinal,
                encomenda.getCustoMateriais(),
                encomenda.getMargem(),
                margemPercentual,
                encomenda.getAlteracoes().size(),
                encomenda.getQuantidadeRetrabalhos()
        );
    }

    public static List<AlteracaoPendenteResponse> paraAlteracoesPendentes(EncomendaEntity encomenda) {
        return encomenda.getAlteracoes().stream()
                .filter(AlteracaoEncomendaEntity::isPendente)
                .map(a -> new AlteracaoPendenteResponse(
                        encomenda.getId(),
                        encomenda.getCodigo(),
                        encomenda.getStatus(),
                        encomenda.getDataEntregaPrevista(),
                        a.getId(),
                        a.getDescricao(),
                        a.getItem() != null ? a.getItem().getProduto().getNome() : null,
                        a.getPersonalizacaoNova(),
                        a.isGeraRetrabalho(),
                        a.getRegistradaPor().getNome(),
                        a.getDataSolicitacao()))
                .toList();
    }

    private static EncomendaDetalheResponse.Item paraItem(ItemEncomendaEntity item) {
        return new EncomendaDetalheResponse.Item(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getSubtotal(),
                item.getPersonalizacao(),
                item.getVersaoPersonalizacao());
    }

    private static EncomendaDetalheResponse.Alteracao paraAlteracao(AlteracaoEncomendaEntity alteracao) {
        return new EncomendaDetalheResponse.Alteracao(
                alteracao.getId(),
                alteracao.getItem() != null ? alteracao.getItem().getId() : null,
                alteracao.getDescricao(),
                alteracao.getPersonalizacaoAnterior(),
                alteracao.getPersonalizacaoNova(),
                alteracao.getStatus(),
                alteracao.isGeraRetrabalho(),
                alteracao.getRegistradaPor().getNome(),
                alteracao.getDataSolicitacao(),
                alteracao.getCienciaPor() != null ? alteracao.getCienciaPor().getNome() : null,
                alteracao.getDataCiencia());
    }

    private static EncomendaDetalheResponse.Historico paraHistorico(HistoricoStatusEncomendaEntity historico) {
        return new EncomendaDetalheResponse.Historico(
                historico.getStatusAnterior(),
                historico.getStatusNovo(),
                historico.getResponsavel(),
                historico.getObservacao(),
                historico.getDataAlteracao());
    }
}
