package com.drogaria.erp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EntradaRequest(
        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @NotBlank(message = "O número do lote é obrigatório")
        @Size(max = 100, message = "O lote deve ter no máximo 100 caracteres")
        String numeroLote,

        @NotNull(message = "A data de validade é obrigatória")
        LocalDate dataValidade,

        @Positive(message = "A quantidade deve ser maior que zero")
        int quantidade
) {
}
