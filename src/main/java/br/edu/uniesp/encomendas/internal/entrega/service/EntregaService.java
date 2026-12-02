package br.edu.uniesp.encomendas.internal.entrega.service;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import br.edu.uniesp.encomendas.internal.colaborador.service.ColaboradorService;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.service.EncomendaService;
import br.edu.uniesp.encomendas.internal.entrega.dto.EntregaResponse;
import br.edu.uniesp.encomendas.internal.entrega.dto.RegistrarEntregaRequest;
import br.edu.uniesp.encomendas.internal.entrega.entity.EntregaEntity;
import br.edu.uniesp.encomendas.internal.entrega.mapper.EntregaMapper;
import br.edu.uniesp.encomendas.internal.entrega.repository.EntregaRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final EncomendaService encomendaService;
    private final ColaboradorService colaboradorService;

    /** A entidade Encomenda bloqueia a entrega se ela não estiver pronta ou tiver saldo devedor. */
    @Transactional
    public EntregaResponse registrarEntrega(Long encomendaId, RegistrarEntregaRequest request) {
        EncomendaEntity encomenda = encomendaService.buscarEntidadePorId(encomendaId);
        ColaboradorEntity entregador = colaboradorService.buscarAtivoPorId(request.colaboradorId());
        EntregaEntity entrega = encomenda.registrarEntrega(request.tipo(), request.endereco(),
                request.recebidoPor(), entregador);
        entregaRepository.save(entrega);
        return EntregaMapper.paraResposta(entrega);
    }

    @Transactional(readOnly = true)
    public EntregaResponse buscarPorEncomenda(Long encomendaId) {
        return entregaRepository.findByEncomendaId(encomendaId)
                .map(EntregaMapper::paraResposta)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega da encomenda", encomendaId));
    }
}
