package com.drogaria.erp.dto;

public record EstoqueResponse(
        Long produtoId,
        String nome,
        String codigoBarras,
        boolean controlado,
        int quantidadeTotal
) {
}
