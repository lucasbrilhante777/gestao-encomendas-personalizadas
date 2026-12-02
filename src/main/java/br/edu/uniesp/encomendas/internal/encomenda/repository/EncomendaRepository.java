package br.edu.uniesp.encomendas.internal.encomenda.repository;

import br.edu.uniesp.encomendas.internal.encomenda.entity.EncomendaEntity;
import br.edu.uniesp.encomendas.internal.encomenda.entity.StatusEncomenda;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EncomendaRepository extends JpaRepository<EncomendaEntity, Long> {

    Optional<EncomendaEntity> findByCodigo(String codigo);

    List<EncomendaEntity> findByStatusIn(Collection<StatusEncomenda> status);

    List<EncomendaEntity> findByStatusInAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(
            Collection<StatusEncomenda> status, LocalDate inicio, LocalDate fim);

    List<EncomendaEntity> findByStatusInAndDataEntregaPrevistaLessThanEqualOrderByDataEntregaPrevistaAsc(
            Collection<StatusEncomenda> status, LocalDate limite);

    List<EncomendaEntity> findByStatusAndDataEntregaPrevistaBetweenOrderByDataEntregaPrevistaAsc(
            StatusEncomenda status, LocalDate inicio, LocalDate fim);

    @Query("""
            SELECT e FROM EncomendaEntity e
            WHERE (:status IS NULL OR e.status = :status)
              AND (:clienteId IS NULL OR e.cliente.id = :clienteId)
              AND (:dataInicio IS NULL OR e.dataEntregaPrevista >= :dataInicio)
              AND (:dataFim IS NULL OR e.dataEntregaPrevista <= :dataFim)
            """)
    Page<EncomendaEntity> pesquisar(@Param("status") StatusEncomenda status,
                                    @Param("clienteId") Long clienteId,
                                    @Param("dataInicio") LocalDate dataInicio,
                                    @Param("dataFim") LocalDate dataFim,
                                    Pageable pageable);
}
