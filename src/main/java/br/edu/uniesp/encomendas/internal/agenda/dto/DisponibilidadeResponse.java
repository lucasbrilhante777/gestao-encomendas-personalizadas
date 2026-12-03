package br.edu.uniesp.encomendas.internal.agenda.dto;

import java.time.LocalDate;

public record DisponibilidadeResponse(
        LocalDate dataSolicitada,
        int minutosNecessarios,
        int minutosLivres,
        boolean disponivel,
        LocalDate proximaDataDisponivel
) {
}
