package br.edu.uniesp.encomendas.internal.agenda.service;

import br.edu.uniesp.encomendas.config.EncomendasProperties;
import br.edu.uniesp.encomendas.internal.agenda.dto.DisponibilidadeResponse;
import br.edu.uniesp.encomendas.internal.agenda.dto.OcupacaoDiaResponse;
import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.edu.uniesp.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Agenda de produção: mostra quanto de cada dia já está comprometido para que o atendimento
 * não prometa datas em que a produção já está lotada.
 * Simplificação da 1ª versão: a carga de uma encomenda é contada no dia da entrega prevista.
 */
@Service
@RequiredArgsConstructor
public class AgendaService {

    private static final int DIAS_BUSCA_PROXIMA_DATA = 60;

    private final EncomendaRepository encomendaRepository;
    private final EncomendasProperties properties;

    @Transactional(readOnly = true)
    public List<OcupacaoDiaResponse> consultarAgenda(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("A data final deve ser posterior à data inicial.");
        }
        Map<LocalDate, List<EncomendaEntity>> porDia = buscarCompromissos(inicio, fim).stream()
                .collect(Collectors.groupingBy(EncomendaEntity::getDataEntregaPrevista));

        int capacidade = properties.capacidadeDiariaMinutos();
        List<OcupacaoDiaResponse> agenda = new ArrayList<>();
        for (LocalDate dia = inicio; !dia.isAfter(fim); dia = dia.plusDays(1)) {
            List<EncomendaEntity> doDia = porDia.getOrDefault(dia, List.of());
            int ocupados = doDia.stream().mapToInt(EncomendaEntity::getTempoProducaoMinutos).sum();
            agenda.add(new OcupacaoDiaResponse(
                    dia,
                    capacidade,
                    ocupados,
                    Math.max(0, capacidade - ocupados),
                    capacidade == 0 ? 100 : (ocupados * 100) / capacidade,
                    ocupados >= capacidade,
                    doDia.stream().map(e -> e.getCodigo() + " - " + e.getCliente().getNome()).toList()));
        }
        return agenda;
    }

    @Transactional(readOnly = true)
    public DisponibilidadeResponse verificarDisponibilidade(LocalDate data, int minutosNecessarios) {
        int livres = minutosLivres(data, null);
        return new DisponibilidadeResponse(
                data,
                minutosNecessarios,
                livres,
                livres >= minutosNecessarios,
                proximaDataDisponivel(data, minutosNecessarios, null));
    }

    /**
     * Impede que uma encomenda seja confirmada (ou remarcada) para um dia sem capacidade.
     * A própria encomenda é desconsiderada no cálculo, para permitir remarcações e inclusão de itens.
     */
    @Transactional(readOnly = true)
    public void validarCapacidade(EncomendaEntity encomenda, LocalDate data) {
        int necessarios = encomenda.getTempoProducaoMinutos();
        int livres = minutosLivres(data, encomenda.getId());
        if (necessarios > livres) {
            LocalDate sugestao = proximaDataDisponivel(data, necessarios, encomenda.getId());
            throw new RegraNegocioException("Capacidade de produção insuficiente em " + data
                    + ": necessários " + necessarios + " min, livres " + livres + " min."
                    + (sugestao != null ? " Próxima data disponível: " + sugestao + "." : ""));
        }
    }

    private int minutosLivres(LocalDate data, Long ignorarEncomendaId) {
        int ocupados = buscarCompromissos(data, data).stream()
                .filter(e -> !Objects.equals(e.getId(), ignorarEncomendaId))
                .mapToInt(EncomendaEntity::getTempoProducaoMinutos)
                .sum();
        return Math.max(0, properties.capacidadeDiariaMinutos() - ocupados);
    }

    private LocalDate proximaDataDisponivel(LocalDate apartirDe, int minutosNecessarios, Long ignorarEncomendaId) {
        for (int i = 0; i <= DIAS_BUSCA_PROXIMA_DATA; i++) {
            LocalDate dia = apartirDe.plusDays(i);
            if (minutosLivres(dia, ignorarEncomendaId) >= minutosNecessarios) {
                return dia;
            }
        }
        return null;
    }

    private List<EncomendaEntity> buscarCompromissos(LocalDate inicio, LocalDate fim) {
        return encomendaRepository.findByStatusInAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(
                StatusEncomenda.OCUPAM_PRODUCAO, inicio, fim);
    }
}
