package br.edu.uniesp.encomendas.internal.agenda.dto;

import java.time.LocalDate;
import java.util.List;

public record OcupacaoDiaResponse(
        LocalDate data,
        int capacidadeMinutos,
        int minutosOcupados,
        int minutosLivres,
        int percentualOcupado,
        boolean lotado,
        List<String> encomendas
) {
}
