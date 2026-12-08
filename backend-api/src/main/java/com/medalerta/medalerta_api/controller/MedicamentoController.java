package com.medalerta.medalerta_api.controller;

import com.medalerta.medalerta_api.model.Medicamento;
import com.medalerta.medalerta_api.service.MedicamentosService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicamentos")
public class MedicamentoController {

    private final MedicamentosService medicamentosService;

    public MedicamentoController(MedicamentosService medicamentosService) {
        this.medicamentosService = medicamentosService;
    }

    @GetMapping
    public List<Medicamento> listarTodos() {
        return medicamentosService.listarTodos();
    }
}