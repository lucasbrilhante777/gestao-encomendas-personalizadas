package br.edu.uniesp.encomendas.internal.pagamento.service;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.colaborador.service.ColaboradorService;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.edu.uniesp.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.edu.uniesp.encomendas.internal.encomenda.service.EncomendaService;
import br.edu.uniesp.encomendas.internal.pagamento.dto.ExtratoPagamentoResponse;
import br.edu.uniesp.encomendas.internal.pagamento.dto.RegistrarPagamentoRequest;
import br.edu.uniesp.encomendas.internal.pagamento.mapper.PagamentoMapper;
import br.edu.uniesp.encomendas.internal.pagamento.repository.PagamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final EncomendaRepository encomendaRepository;
    private final EncomendaService encomendaService;
    private final ColaboradorService colaboradorService;

    @Transactional
    public ExtratoPagamentoResponse registrarPagamento(Long encomendaId, RegistrarPagamentoRequest request) {
        EncomendaEntity encomenda = encomendaService.buscarEntidadePorId(encomendaId);
        ColaboradorEntity colaborador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        pagamentoRepository.save(encomenda.registrarPagamento(
                request.valor(), request.tipo(), request.forma(), colaborador, request.observacao()));
        return PagamentoMapper.paraExtrato(encomenda);
    }

    @Transactional(readOnly = true)
    public ExtratoPagamentoResponse consultarExtrato(Long encomendaId) {
        return PagamentoMapper.paraExtrato(encomendaService.buscarEntidadePorId(encomendaId));
    }

    /**
     * Encomendas em andamento que ainda têm valor a receber, ordenadas pela data de entrega.
     * As PRONTAS aparecem primeiro, pois são as que serão entregues em breve.
     */
    @Transactional(readOnly = true)
    public List<ExtratoPagamentoResponse> listarPendentesDeRecebimento() {
        return encomendaRepository.findByStatusIn(StatusEncomenda.EM_ANDAMENTO).stream()
                .filter(e -> !e.isQuitada())
                .sorted(Comparator.comparing((EncomendaEntity e) -> e.getStatus() != StatusEncomenda.PRONTA)
                        .thenComparing(EncomendaEntity::getDataEntregaPrevista))
                .map(PagamentoMapper::paraExtrato)
                .toList();
    }
}
