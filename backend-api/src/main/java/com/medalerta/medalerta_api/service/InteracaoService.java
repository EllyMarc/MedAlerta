package com.medalerta.medalerta_api.service;

import com.medalerta.medalerta_api.dto.InteracaoResponse;
import com.medalerta.medalerta_api.model.Interacao;
import com.medalerta.medalerta_api.model.Medicamento;
import com.medalerta.medalerta_api.repository.InteracaoRepository;
import com.medalerta.medalerta_api.repository.MedicamentoRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InteracaoService {

    private final InteracaoRepository interacaoRepository;
    private final MedicamentoRepository medicamentoRepository;

    public InteracaoService(
            InteracaoRepository interacaoRepository,
            MedicamentoRepository medicamentoRepository) {
        this.interacaoRepository = interacaoRepository;
        this.medicamentoRepository = medicamentoRepository;
    }

    public List<Interacao> listarTodas() {
        return interacaoRepository.findAll();
    }

    public List<InteracaoResponse> analisarInteracoes(List<Long> medicamentosIds) {

        List<Medicamento> medicamentos =
                medicamentoRepository.findAllById(medicamentosIds);

        List<Long> principiosIds = medicamentos.stream()
                .map(medicamento -> medicamento.getPrincipioAtivo().getPrincipioId())
                .toList();

        List<Interacao> interacoes = interacaoRepository.findAll();

        return interacoes.stream()
                .filter(interacao ->
                        principiosIds.contains(interacao.getPrincipioA().getPrincipioId())
                        && principiosIds.contains(interacao.getPrincipioB().getPrincipioId()))
                .map(interacao -> new InteracaoResponse(
                        interacao.getPrincipioA().getNome(),
                        interacao.getPrincipioB().getNome(),
                        interacao.getGravidade(),
                        interacao.getDescricao()
                ))
                .collect(Collectors.toList());
    }
}