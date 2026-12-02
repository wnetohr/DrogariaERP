package com.drogaria.erp.repository;

import com.drogaria.erp.entity.DispensacaoControlada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispensacaoControladaRepository extends JpaRepository<DispensacaoControlada, Long> {

    List<DispensacaoControlada> findByMovimentacaoIdIn(List<Long> ids);
}
