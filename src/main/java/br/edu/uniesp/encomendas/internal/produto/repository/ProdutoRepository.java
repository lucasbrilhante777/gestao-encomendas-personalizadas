package br.edu.uniesp.encomendas.internal.produto.repository;

import br.edu.uniesp.encomendas.internal.produto.entity.ProdutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);
}
