package com.drogaria.erp.controller;

import com.drogaria.erp.dto.SaidaRequest;
import com.drogaria.erp.dto.SaidaResponse;
import com.drogaria.erp.service.SaidaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/saidas")
public class SaidaController {

    private final SaidaService service;

    public SaidaController(SaidaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaidaResponse registrar(@Valid @RequestBody SaidaRequest request) {
        return service.registrar(request);
    }
}
