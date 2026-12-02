package com.drogaria.erp.repository;

import com.drogaria.erp.entity.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    Optional<Lote> findByProdutoIdAndNumeroLote(Long produtoId, String numeroLote);

    List<Lote> findByProdutoIdOrderByDataValidadeAscIdAsc(Long produtoId);

    @Query("SELECT l.produto.id, SUM(l.quantidadeAtual) FROM Lote l GROUP BY l.produto.id")
    List<Object[]> somaQuantidadePorProduto();
}
