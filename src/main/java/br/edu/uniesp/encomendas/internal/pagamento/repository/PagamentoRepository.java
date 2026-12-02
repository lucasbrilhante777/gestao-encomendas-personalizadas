package br.edu.uniesp.encomendas.internal.pagamento.repository;

import br.edu.uniesp.encomendas.internal.pagamento.entity.PagamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {

    java.util.List<PagamentoEntity> findByEncomendaIdOrderByDataPagamentoAsc(Long encomendaId);
}
