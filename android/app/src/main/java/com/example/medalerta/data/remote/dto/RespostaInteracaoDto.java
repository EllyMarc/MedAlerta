package com.example.medalerta.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class RespostaInteracaoDto implements Serializable {

    @SerializedName("total_interacoes")
    private int totalInteracoes;

    @SerializedName("alertas")
    private List<AlertaInteracaoDto> alertas;

    public RespostaInteracaoDto(){}

    public RespostaInteracaoDto(int totalInteracoes, List<AlertaInteracaoDto> alertas){
        this.totalInteracoes = totalInteracoes;
        this.alertas = alertas;
    }

    public int getTotalInteracoes() { return totalInteracoes; }
    public void setTotalInteracoes(int totalInteracoes) {
        this.totalInteracoes = totalInteracoes; }

    public List<AlertaInteracaoDto> getAlertas(){ return alertas; }

    public void setAlertas(List<AlertaInteracaoDto> alertas) {
        this.alertas = alertas;
    }
}