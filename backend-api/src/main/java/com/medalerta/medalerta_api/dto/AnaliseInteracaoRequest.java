package com.medalerta.medalerta_api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AnaliseInteracaoRequest {

    @NotEmpty(message = "A lista de medicamentos não pode estar vazia.")
    private List<@NotNull Long> medicamentosIds;

    public List<Long> getMedicamentosIds() {
        return medicamentosIds;
    }

    public void setMedicamentosIds(List<Long> medicamentosIds) {
        this.medicamentosIds = medicamentosIds;
    }
}