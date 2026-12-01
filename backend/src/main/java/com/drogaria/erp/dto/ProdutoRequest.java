package com.drogaria.erp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
        String nome,

        @Size(max = 64, message = "O código de barras deve ter no máximo 64 caracteres")
        String codigoBarras,

        @Size(max = 255, message = "O fabricante deve ter no máximo 255 caracteres")
        String fabricante,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.0", message = "O preço não pode ser negativo")
        BigDecimal preco,

        boolean controlado,

        @Size(max = 255, message = "O princípio ativo deve ter no máximo 255 caracteres")
        String principioAtivo
) {
}
