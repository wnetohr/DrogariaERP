package com.drogaria.erp.dto;

import java.time.LocalDate;

public record LoteResponse(
        Long id,
        Long produtoId,
        String numeroLote,
        LocalDate dataValidade,
        int quantidadeAtual
) {
}
