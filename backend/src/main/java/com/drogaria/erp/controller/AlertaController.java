package com.drogaria.erp.controller;

import com.drogaria.erp.dto.AlertaResponse;
import com.drogaria.erp.service.AlertaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlertaResponse> listar(@RequestParam(defaultValue = "30") int dias) {
        return service.listar(dias);
    }
}
