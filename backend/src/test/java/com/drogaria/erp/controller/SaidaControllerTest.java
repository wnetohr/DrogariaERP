package com.drogaria.erp.controller;

import com.drogaria.erp.dto.SaidaRequest;
import com.drogaria.erp.dto.SaidaResponse;
import com.drogaria.erp.service.SaidaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SaidaController.class)
class SaidaControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SaidaService service;

    @Test
    void registraSaidaComStatus201() throws Exception {
        when(service.registrar(any(SaidaRequest.class)))
                .thenReturn(new SaidaResponse(1L, "Dipirona", false, 2, List.of(), null));

        mvc.perform(post("/api/saidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":1,\"quantidade\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.produtoNome").value("Dipirona"));
    }

    @Test
    void erroDeNegocioRetornaMensagemNoCampoErro() throws Exception {
        when(service.registrar(any(SaidaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Para medicamentos controlados, informe paciente, prescritor e CRM"));

        mvc.perform(post("/api/saidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":1,\"quantidade\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Para medicamentos controlados, informe paciente, prescritor e CRM"));
    }

    @Test
    void produtoInexistenteRetorna404ComMensagem() throws Exception {
        when(service.registrar(any(SaidaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        mvc.perform(post("/api/saidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":99,\"quantidade\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Produto não encontrado"));
    }

    @Test
    void validacaoDoCorpoRetornaMensagensDosCampos() throws Exception {
        mvc.perform(post("/api/saidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("O produto é obrigatório"),
                        org.hamcrest.Matchers.containsString("A quantidade deve ser maior que zero"))));
        verifyNoInteractions(service);
    }

    @Test
    void jsonMalFormadoRetornaMensagemAmigavel() throws Exception {
        mvc.perform(post("/api/saidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{quebrado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Corpo da requisição inválido ou mal formatado"));
    }
}
