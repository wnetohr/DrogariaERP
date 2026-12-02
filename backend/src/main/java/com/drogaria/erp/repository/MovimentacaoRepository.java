package com.drogaria.erp.repository;

import com.drogaria.erp.entity.Movimentacao;
import com.drogaria.erp.entity.TipoMovimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    @Query("""
            SELECT m FROM Movimentacao m
            JOIN FETCH m.lote l
            JOIN FETCH l.produto p
            WHERE (:produtoId IS NULL OR p.id = :produtoId)
              AND m.dataHora >= :dataInicio
              AND m.dataHora <= :dataFim
              AND (:tipo IS NULL OR m.tipo = :tipo)
            ORDER BY m.dataHora DESC, m.id DESC
            """)
    List<Movimentacao> buscarFiltrado(
            @Param("produtoId") Long produtoId,
            @Param("dataInicio") OffsetDateTime dataInicio,
            @Param("dataFim") OffsetDateTime dataFim,
            @Param("tipo") TipoMovimentacao tipo);
}
