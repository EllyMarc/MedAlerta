package com.medalerta.medalerta_api.service;

import com.medalerta.medalerta_api.model.PrincipioAtivo;
import com.medalerta.medalerta_api.repository.PrincipioAtivoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrincipioAtivoService {

    private final PrincipioAtivoRepository principioAtivoRepository;

    public PrincipioAtivoService(PrincipioAtivoRepository principioAtivoRepository) {
        this.principioAtivoRepository = principioAtivoRepository;
    }

    public List<PrincipioAtivo> listarTodos() {
        return principioAtivoRepository.findAll();
    }
}