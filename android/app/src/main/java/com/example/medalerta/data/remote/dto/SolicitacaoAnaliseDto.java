package com.example.medalerta.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class SolicitacaoAnaliseDto implements Serializable {
    @SerializedName("medicamentosIds")
    private List<Integer> medicamentosIds;

    public SolicitacaoAnaliseDto() {}

    public SolicitacaoAnaliseDto(List<Integer> medicamentosIds){
        this.medicamentosIds = medicamentosIds;
    }

    public List<Integer> getMedicamentosIds(){

        return medicamentosIds;
    }

    public void setMedicamentosIds(List<Integer> medicamentosIds) {
        this.medicamentosIds = medicamentosIds;
    }
}