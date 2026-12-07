package com.medalerta.medalerta_api.controller;

import com.medalerta.medalerta_api.dto.AnaliseInteracaoRequest;
import com.medalerta.medalerta_api.dto.InteracaoResponse;
import com.medalerta.medalerta_api.service.InteracaoService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interacoes")
public class InteracaoController {

    private final InteracaoService interacaoService;

    public InteracaoController(InteracaoService interacaoService) {
        this.interacaoService = interacaoService;
    }

    @GetMapping
    public List<InteracaoResponse> listarTodas() {
        return interacaoService.listarTodas()
                .stream()
                .map(interacao -> new InteracaoResponse(
                        interacao.getPrincipioA().getNome(),
                        interacao.getPrincipioB().getNome(),
                        interacao.getGravidade(),
                        interacao.getDescricao()
                ))
                .toList();
    }

    @PostMapping("/analisar")
    public List<InteracaoResponse> analisar(
            @Valid @RequestBody AnaliseInteracaoRequest request) {

        return interacaoService.analisarInteracoes(
                request.getMedicamentosIds()
        );
    }
}