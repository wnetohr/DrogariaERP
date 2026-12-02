package com.drogaria.erp.service;

import com.drogaria.erp.dto.MovimentacaoResponse;
import com.drogaria.erp.entity.DispensacaoControlada;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.entity.Movimentacao;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.entity.TipoMovimentacao;
import com.drogaria.erp.repository.DispensacaoControladaRepository;
import com.drogaria.erp.repository.MovimentacaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MovimentacaoService {

    private static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);
    private static final LocalDate DATA_MAXIMA = LocalDate.of(9999, 12, 31);

    private final MovimentacaoRepository movimentacaoRepository;
    private final DispensacaoControladaRepository dispensacaoControladaRepository;

    public MovimentacaoService(
            MovimentacaoRepository movimentacaoRepository,
            DispensacaoControladaRepository dispensacaoControladaRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.dispensacaoControladaRepository = dispensacaoControladaRepository;
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> listar(Long produtoId, LocalDate dataInicio, LocalDate dataFim, String tipo) {
        TipoMovimentacao tipoEnum = parseTipo(tipo);

        // Sem filtro de data, usa limites amplos: o PostgreSQL não infere o tipo de um parâmetro nulo em "IS NULL".
        LocalDate de = dataInicio == null ? DATA_MINIMA : dataInicio;
        LocalDate ate = dataFim == null ? DATA_MAXIMA : dataFim;
        OffsetDateTime inicio = de.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime fim = ate.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toOffsetDateTime();

        List<Movimentacao> movimentacoes = movimentacaoRepository.buscarFiltrado(produtoId, inicio, fim, tipoEnum);

        List<Long> ids = movimentacoes.stream().map(Movimentacao::getId).toList();
        Map<Long, DispensacaoControlada> dispensacoes = ids.isEmpty()
                ? Map.of()
                : dispensacaoControladaRepository.findByMovimentacaoIdIn(ids).stream()
                        .collect(Collectors.toMap(d -> d.getMovimentacao().getId(), Function.identity()));

        return movimentacoes.stream()
                .map(m -> toResponse(m, dispensacoes.get(m.getId())))
                .toList();
    }

    private static TipoMovimentacao parseTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return null;
        }
        try {
            return TipoMovimentacao.valueOf(tipo.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido. Use 'entrada' ou 'saida'");
        }
    }

    private static MovimentacaoResponse toResponse(Movimentacao m, DispensacaoControlada d) {
        Lote lote = m.getLote();
        Produto produto = lote.getProduto();
        return new MovimentacaoResponse(
                m.getId(),
                m.getTipo().name().toLowerCase(),
                m.getQuantidade(),
                m.getDataHora(),
                m.getUsuario(),
                produto.getId(),
                produto.getNome(),
                lote.getNumeroLote(),
                d == null ? null : d.getId(),
                d == null ? null : d.getPaciente(),
                d == null ? null : d.getPrescritor(),
                d == null ? null : d.getCrm()
        );
    }
}
