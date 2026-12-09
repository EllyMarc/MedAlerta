package com.example.medalerta.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MedicamentosDto implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("nomeComercial")
    private String nomeComercial;

    @SerializedName("principiosAtivos")
    private List<String> principiosAtivos;

    public MedicamentosDto() {
        this.principiosAtivos = new ArrayList<>();
    }

    public MedicamentosDto(int id, String nomeComercial, List<String> principiosAtivos) {
        this.id = id;
        this.nomeComercial = nomeComercial;
        this.principiosAtivos = principiosAtivos != null ? principiosAtivos : new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeComercial() {
        return nomeComercial;
    }

    public void setNomeComercial(String nomeComercial) {
        this.nomeComercial = nomeComercial;
    }

    public List<String> getPrincipiosAtivos() {
        return principiosAtivos;
    }

    public void setPrincipiosAtivos(List<String> principiosAtivos) {
        this.principiosAtivos = principiosAtivos;
    }
}