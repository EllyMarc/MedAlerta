package com.medalerta.medalerta_api.controller;

import com.medalerta.medalerta_api.model.PrincipioAtivo;
import com.medalerta.medalerta_api.service.PrincipioAtivoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/principios-ativos")
public class PrincipioAtivoController {

    private final PrincipioAtivoService principioAtivoService;

    public PrincipioAtivoController(PrincipioAtivoService principioAtivoService) {
        this.principioAtivoService = principioAtivoService;
    }

    @GetMapping
    public List<PrincipioAtivo> listarTodos() {
        return principioAtivoService.listarTodos();
    }
}