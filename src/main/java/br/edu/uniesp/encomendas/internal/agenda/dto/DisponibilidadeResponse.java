package br.edu.uniesp.encomendas.internal.agenda.dto;

import java.time.LocalDate;

/** Resposta para o atendente antes de prometer uma data ao cliente. */
public record DisponibilidadeResponse(
        LocalDate dataSolicitada,
        int minutosNecessarios,
        int minutosLivres,
        boolean disponivel,
        LocalDate proximaDataDisponivel
) {
}
