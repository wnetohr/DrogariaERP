package com.drogaria.erp.dto;

import java.time.OffsetDateTime;

public record MovimentacaoResponse(
        Long id,
        String tipo,
        int quantidade,
        OffsetDateTime dataHora,
        String usuario,
        Long produtoId,
        String produtoNome,
        String numeroLote,
        Long dispensacaoId,
        String paciente,
        String prescritor,
        String crm
) {
}
