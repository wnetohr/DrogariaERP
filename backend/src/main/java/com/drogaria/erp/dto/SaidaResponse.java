package com.drogaria.erp.dto;

import java.time.LocalDate;
import java.util.List;

public record SaidaResponse(
        Long produtoId,
        String produtoNome,
        boolean controlado,
        int quantidade,
        List<LoteBaixa> baixas,
        Long dispensacaoId
) {

    public record LoteBaixa(
            Long loteId,
            String numeroLote,
            LocalDate dataValidade,
            int quantidadeBaixada,
            int quantidadeRestante
    ) {
    }
}
