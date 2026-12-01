package com.drogaria.erp.service;

import com.drogaria.erp.dto.ProdutoRequest;
import com.drogaria.erp.dto.ProdutoResponse;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(String busca) {
        List<Produto> produtos;
        if (busca == null || busca.isBlank()) {
            produtos = repository.findAll();
        } else {
            produtos = repository.findByNomeContainingIgnoreCaseOrCodigoBarrasContainingIgnoreCase(busca, busca);
        }
        return produtos.stream().map(ProdutoService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = new Produto();
        aplicar(produto, request);
        return toResponse(repository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarEntidade(id);
        aplicar(produto, request);
        return toResponse(repository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private Produto buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    private static void aplicar(Produto produto, ProdutoRequest request) {
        produto.setNome(request.nome());
        produto.setCodigoBarras(request.codigoBarras());
        produto.setFabricante(request.fabricante());
        produto.setPreco(request.preco());
        produto.setControlado(request.controlado());
        produto.setPrincipioAtivo(request.principioAtivo());
    }

    private static ProdutoResponse toResponse(Produto p) {
        return new ProdutoResponse(
                p.getId(),
                p.getNome(),
                p.getCodigoBarras(),
                p.getFabricante(),
                p.getPreco(),
                p.isControlado(),
                p.getPrincipioAtivo()
        );
    }
}
