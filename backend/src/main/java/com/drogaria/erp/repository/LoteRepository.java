package com.drogaria.erp.repository;

import com.drogaria.erp.entity.Lote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    Optional<Lote> findByProdutoIdAndNumeroLote(Long produtoId, String numeroLote);

    List<Lote> findByProdutoIdOrderByDataValidadeAscIdAsc(Long produtoId);
}
