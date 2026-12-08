package com.medalerta.medalerta_api.service;

import com.medalerta.medalerta_api.model.Medicamento;
import com.medalerta.medalerta_api.repository.MedicamentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicamentosService {

    private final MedicamentoRepository medicamentoRepository;
    
    public MedicamentosService(MedicamentoRepository medicamentoRepository) {        this.medicamentoRepository = medicamentoRepository;
    }

    public List<Medicamento> listarTodos() {
        return medicamentoRepository.findAll();
    }
}