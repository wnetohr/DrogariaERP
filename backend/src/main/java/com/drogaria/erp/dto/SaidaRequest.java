package com.drogaria.erp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SaidaRequest(
        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @Positive(message = "A quantidade deve ser maior que zero")
        int quantidade,

        String paciente,
        String prescritor,
        String crm
) {
}
