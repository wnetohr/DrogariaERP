package com.drogaria.erp.service;

import com.drogaria.erp.dto.EstoqueResponse;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.repository.LoteRepository;
import com.drogaria.erp.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final LoteRepository loteRepository;

    public EstoqueService(ProdutoRepository produtoRepository, LoteRepository loteRepository) {
        this.produtoRepository = produtoRepository;
        this.loteRepository = loteRepository;
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> listar() {
        Map<Long, Integer> totais = new HashMap<>();
        for (Object[] row : loteRepository.somaQuantidadePorProduto()) {
            Long produtoId = (Long) row[0];
            int total = row[1] == null ? 0 : ((Number) row[1]).intValue();
            totais.put(produtoId, total);
        }

        return produtoRepository.findAll().stream()
                .sorted(Comparator.comparing(Produto::getNome))
                .map(produto -> new EstoqueResponse(
                        produto.getId(),
                        produto.getNome(),
                        produto.getCodigoBarras(),
                        produto.isControlado(),
                        totais.getOrDefault(produto.getId(), 0)))
                .toList();
    }
}
