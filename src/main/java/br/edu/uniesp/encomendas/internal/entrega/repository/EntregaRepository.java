package br.edu.uniesp.encomendas.internal.entrega.repository;

import br.edu.uniesp.encomendas.internal.entrega.entity.EntregaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntregaRepository extends JpaRepository<EntregaEntity, Long> {

    java.util.Optional<EntregaEntity> findByEncomendaId(Long encomendaId);
}
