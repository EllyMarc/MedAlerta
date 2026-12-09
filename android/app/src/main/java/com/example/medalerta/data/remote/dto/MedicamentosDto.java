package com.example.medalerta.data.remote.dto;

import com.example.medalerta.model.PrincipioAtivo;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class MedicamentosDto implements Serializable {

    @SerializedName("medId")
    private int medId;

    @SerializedName("nome")
    private String nome;

    @SerializedName("classe")
    private String classe;

    @SerializedName("principioAtivo")
    private PrincipioAtivo principioAtivo;

    public MedicamentosDto() {
    }

    public int getMedId() {
        return medId;
    }

    public void setMedId(int medId) {
        this.medId = medId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }

    public PrincipioAtivo getPrincipioAtivo() {
        return principioAtivo;
    }

    public void setPrincipioAtivo(PrincipioAtivo principioAtivo) {
        this.principioAtivo = principioAtivo;
    }
}
