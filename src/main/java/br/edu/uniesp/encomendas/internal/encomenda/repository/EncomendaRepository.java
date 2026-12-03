package br.edu.uniesp.encomendas.internal.encomenda.repository;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EncomendaRepository extends JpaRepository<EncomendaEntity, Long>,
        JpaSpecificationExecutor<EncomendaEntity> {

    Optional<EncomendaEntity> findByCodigo(String codigo);

    List<EncomendaEntity> findByStatusIn(Collection<StatusEncomenda> status);

    List<EncomendaEntity> findByStatusInAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(
            Collection<StatusEncomenda> status, LocalDate inicio, LocalDate fim);

    List<EncomendaEntity> findByStatusInAndDataEntregaPrevistaLessThanEqualOrderByDataEntregaPrevistaAsc(
            Collection<StatusEncomenda> status, LocalDate limite);

    List<EncomendaEntity> findByStatusAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(
            StatusEncomenda status, LocalDate inicio, LocalDate fim);
}
