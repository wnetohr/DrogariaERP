package com.drogaria.erp.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        String codigoBarras,
        String fabricante,
        BigDecimal preco,
        boolean controlado,
        String principioAtivo
) {
}
