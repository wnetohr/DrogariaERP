package com.drogaria.erp.service;

import com.drogaria.erp.dto.EntradaRequest;
import com.drogaria.erp.dto.EntradaResponse;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.entity.Movimentacao;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.entity.TipoMovimentacao;
import com.drogaria.erp.repository.LoteRepository;
import com.drogaria.erp.repository.MovimentacaoRepository;
import com.drogaria.erp.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
public class EntradaService {

    private final ProdutoRepository produtoRepository;
    private final LoteRepository loteRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public EntradaService(
            ProdutoRepository produtoRepository,
            LoteRepository loteRepository,
            MovimentacaoRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.loteRepository = loteRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public EntradaResponse registrar(EntradaRequest request) {
        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        Lote lote = loteRepository
                .findByProdutoIdAndNumeroLote(produto.getId(), request.numeroLote())
                .orElseGet(() -> criarLote(produto, request));

        lote.setQuantidadeAtual(lote.getQuantidadeAtual() + request.quantidade());
        lote = loteRepository.save(lote);

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setLote(lote);
        movimentacao.setTipo(TipoMovimentacao.ENTRADA);
        movimentacao.setQuantidade(request.quantidade());
        movimentacao.setDataHora(OffsetDateTime.now());
        movimentacao = movimentacaoRepository.save(movimentacao);

        return new EntradaResponse(
                lote.getId(),
                produto.getId(),
                produto.getNome(),
                lote.getNumeroLote(),
                lote.getDataValidade(),
                lote.getQuantidadeAtual(),
                request.quantidade(),
                movimentacao.getId()
        );
    }

    private Lote criarLote(Produto produto, EntradaRequest request) {
        Lote lote = new Lote();
        lote.setProduto(produto);
        lote.setNumeroLote(request.numeroLote());
        lote.setDataValidade(request.dataValidade());
        lote.setQuantidadeAtual(0);
        return lote;
    }
}
