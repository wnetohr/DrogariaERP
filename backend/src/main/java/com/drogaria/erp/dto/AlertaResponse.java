package com.drogaria.erp.dto;

import java.time.LocalDate;

public record AlertaResponse(
        Long loteId,
        Long produtoId,
        String produtoNome,
        String numeroLote,
        LocalDate dataValidade,
        int quantidadeAtual,
        boolean vencido,
        long diasAteValidade
) {
}
