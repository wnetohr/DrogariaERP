package com.drogaria.erp.service;

import com.drogaria.erp.dto.AlertaResponse;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.repository.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class AlertaService {

    private final LoteRepository loteRepository;

    public AlertaService(LoteRepository loteRepository) {
        this.loteRepository = loteRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listar(int dias) {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(Math.max(dias, 0));

        return loteRepository
                .findByDataValidadeLessThanEqualAndQuantidadeAtualGreaterThan(limite, 0)
                .stream()
                .sorted(Comparator.comparing(Lote::getDataValidade))
                .map(lote -> toResponse(lote, hoje))
                .toList();
    }

    private static AlertaResponse toResponse(Lote lote, LocalDate hoje) {
        LocalDate validade = lote.getDataValidade();
        long diasAteValidade = ChronoUnit.DAYS.between(hoje, validade);
        return new AlertaResponse(
                lote.getId(),
                lote.getProduto().getId(),
                lote.getProduto().getNome(),
                lote.getNumeroLote(),
                validade,
                lote.getQuantidadeAtual(),
                validade.isBefore(hoje),
                diasAteValidade
        );
    }
}
