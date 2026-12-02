package br.edu.uniesp.encomendas.internal.encomenda.repository;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtros opcionais da pesquisa de encomendas. Só os filtros informados entram na consulta,
 * o que evita parâmetros nulos (que o PostgreSQL não consegue tipar).
 */
public final class EncomendaSpecifications {

    private EncomendaSpecifications() {
    }

    public static Specification<EncomendaEntity> filtrar(StatusEncomenda status, Long clienteId,
                                                         LocalDate dataInicio, LocalDate dataFim) {
        List<Specification<EncomendaEntity>> filtros = new ArrayList<>();
        if (status != null) {
            filtros.add((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (clienteId != null) {
            filtros.add((root, query, cb) -> cb.equal(root.get("cliente").get("id"), clienteId));
        }
        if (dataInicio != null) {
            filtros.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataEntregaPrevista"), dataInicio));
        }
        if (dataFim != null) {
            filtros.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dataEntregaPrevista"), dataFim));
        }
        return Specification.allOf(filtros);
    }
}
