package com.drogaria.erp.controller;

import com.drogaria.erp.dto.EntradaRequest;
import com.drogaria.erp.dto.EntradaResponse;
import com.drogaria.erp.service.EntradaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entradas")
public class EntradaController {

    private final EntradaService service;

    public EntradaController(EntradaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntradaResponse registrar(@Valid @RequestBody EntradaRequest request) {
        return service.registrar(request);
    }
}
