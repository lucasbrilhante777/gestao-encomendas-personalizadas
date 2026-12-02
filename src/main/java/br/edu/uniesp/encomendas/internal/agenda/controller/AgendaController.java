package br.edu.uniesp.encomendas.internal.agenda.controller;

import br.edu.uniesp.encomendas.internal.agenda.dto.DisponibilidadeResponse;
import br.edu.uniesp.encomendas.internal.agenda.dto.OcupacaoDiaResponse;
import br.edu.uniesp.encomendas.internal.agenda.service.AgendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("agenda")
@RequiredArgsConstructor
public class AgendaController {

    private final AgendaService agendaService;

    /** Ocupação da produção dia a dia (padrão: próximos 14 dias). */
    @GetMapping
    public ResponseEntity<List<OcupacaoDiaResponse>> consultar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        LocalDate dataInicio = inicio != null ? inicio : LocalDate.now();
        LocalDate dataFim = fim != null ? fim : dataInicio.plusDays(13);
        return ResponseEntity.ok(agendaService.consultarAgenda(dataInicio, dataFim));
    }

    /** O atendente consulta antes de prometer uma data ao cliente. */
    @GetMapping("/disponibilidade")
    public ResponseEntity<DisponibilidadeResponse> verificarDisponibilidade(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam int minutosNecessarios) {
        return ResponseEntity.ok(agendaService.verificarDisponibilidade(data, minutosNecessarios));
    }
}
