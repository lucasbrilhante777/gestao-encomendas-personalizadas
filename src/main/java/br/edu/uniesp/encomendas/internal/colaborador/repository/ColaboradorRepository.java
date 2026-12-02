package br.edu.uniesp.encomendas.internal.colaborador.repository;

import br.edu.uniesp.encomendas.internal.colaborador.entity.ColaboradorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColaboradorRepository extends JpaRepository<ColaboradorEntity, Long> {
}
