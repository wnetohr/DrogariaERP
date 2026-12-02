package com.drogaria.erp.service;

import com.drogaria.erp.dto.LoteResponse;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.repository.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoteService {

    private final LoteRepository repository;

    public LoteService(LoteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<LoteResponse> listarPorProduto(Long produtoId) {
        return repository.findByProdutoIdOrderByDataValidadeAscIdAsc(produtoId)
                .stream()
                .map(LoteService::toResponse)
                .toList();
    }

    private static LoteResponse toResponse(Lote lote) {
        return new LoteResponse(
                lote.getId(),
                lote.getProduto().getId(),
                lote.getNumeroLote(),
                lote.getDataValidade(),
                lote.getQuantidadeAtual()
        );
    }
}
