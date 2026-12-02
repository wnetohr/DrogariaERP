package com.drogaria.erp.controller;

import com.drogaria.erp.dto.LoteResponse;
import com.drogaria.erp.service.LoteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {

    private final LoteService service;

    public LoteController(LoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<LoteResponse> listar(@RequestParam Long produtoId) {
        return service.listarPorProduto(produtoId);
    }
}
