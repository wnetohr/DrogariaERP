package com.drogaria.erp.dto;

import java.time.LocalDate;

public record EntradaResponse(
        Long loteId,
        Long produtoId,
        String produtoNome,
        String numeroLote,
        LocalDate dataValidade,
        int quantidadeAtual,
        int quantidadeRecebida,
        Long movimentacaoId
) {
}
