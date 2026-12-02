package com.drogaria.erp.service;

import com.drogaria.erp.dto.SaidaRequest;
import com.drogaria.erp.dto.SaidaResponse;
import com.drogaria.erp.entity.DispensacaoControlada;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.entity.Movimentacao;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.entity.TipoMovimentacao;
import com.drogaria.erp.repository.DispensacaoControladaRepository;
import com.drogaria.erp.repository.LoteRepository;
import com.drogaria.erp.repository.MovimentacaoRepository;
import com.drogaria.erp.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SaidaService {

    private final ProdutoRepository produtoRepository;
    private final LoteRepository loteRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final DispensacaoControladaRepository dispensacaoControladaRepository;

    public SaidaService(
            ProdutoRepository produtoRepository,
            LoteRepository loteRepository,
            MovimentacaoRepository movimentacaoRepository,
            DispensacaoControladaRepository dispensacaoControladaRepository) {
        this.produtoRepository = produtoRepository;
        this.loteRepository = loteRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.dispensacaoControladaRepository = dispensacaoControladaRepository;
    }

    @Transactional
    public SaidaResponse registrar(SaidaRequest request) {
        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        String paciente = trimToNull(request.paciente());
        String prescritor = trimToNull(request.prescritor());
        String crm = trimToNull(request.crm());

        if (produto.isControlado()
                && (paciente == null || prescritor == null || crm == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para medicamentos controlados, informe paciente, prescritor e CRM");
        }

        List<Lote> lotes = loteRepository.findByProdutoIdOrderByDataValidadeAscIdAsc(produto.getId());
        LocalDate hoje = LocalDate.now();

        int restante = request.quantidade();
        int quantidadeVencida = 0;
        List<SaidaResponse.LoteBaixa> baixas = new ArrayList<>();
        Movimentacao primeiraMovimentacao = null;

        for (Lote lote : lotes) {
            if (lote.getQuantidadeAtual() <= 0) {
                continue;
            }
            // Lote vencido (validade anterior a hoje) nunca pode ser dispensado.
            if (lote.getDataValidade().isBefore(hoje)) {
                quantidadeVencida += lote.getQuantidadeAtual();
                continue;
            }
            if (restante <= 0) {
                continue;
            }
            int baixa = Math.min(lote.getQuantidadeAtual(), restante);

            lote.setQuantidadeAtual(lote.getQuantidadeAtual() - baixa);
            loteRepository.save(lote);

            Movimentacao movimentacao = new Movimentacao();
            movimentacao.setLote(lote);
            movimentacao.setTipo(TipoMovimentacao.SAIDA);
            movimentacao.setQuantidade(baixa);
            movimentacao.setDataHora(OffsetDateTime.now());
            movimentacao = movimentacaoRepository.save(movimentacao);

            if (primeiraMovimentacao == null) {
                primeiraMovimentacao = movimentacao;
            }

            baixas.add(new SaidaResponse.LoteBaixa(
                    lote.getId(),
                    lote.getNumeroLote(),
                    lote.getDataValidade(),
                    baixa,
                    lote.getQuantidadeAtual()
            ));
            restante -= baixa;
        }

        if (restante > 0) {
            String mensagem = "Estoque insuficiente para o produto";
            if (quantidadeVencida > 0) {
                mensagem += " (" + quantidadeVencida + " un. em lotes vencidos não podem ser dispensadas)";
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
        }

        Long dispensacaoId = null;
        if (produto.isControlado()) {
            DispensacaoControlada dispensacao = new DispensacaoControlada();
            dispensacao.setMovimentacao(primeiraMovimentacao);
            dispensacao.setPaciente(paciente);
            dispensacao.setPrescritor(prescritor);
            dispensacao.setCrm(crm);
            dispensacao = dispensacaoControladaRepository.save(dispensacao);
            dispensacaoId = dispensacao.getId();
        }

        return new SaidaResponse(
                produto.getId(),
                produto.getNome(),
                produto.isControlado(),
                request.quantidade(),
                baixas,
                dispensacaoId
        );
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
