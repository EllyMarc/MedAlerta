package com.example.medalerta.model;

import java.util.List;

public class Medicamento {

    private String id;
    private String nome;
    private List<String> principiosAtivos;

    public Medicamento(String id, String nome, List<String> principiosAtivos){
        this.id = id;
        this.nome = nome;
        this.principiosAtivos = principiosAtivos;
    }

       public List<String> getPrincipiosAtivos() {
        return principiosAtivos;
    }

    public void setPrincipiosAtivos(List<String> principiosAtivos) {
        this.principiosAtivos = principiosAtivos;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}