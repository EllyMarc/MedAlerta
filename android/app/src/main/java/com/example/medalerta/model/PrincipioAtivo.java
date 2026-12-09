package com.example.medalerta.model;


import java.io.Serial;
import java.io.Serializable;

public class PrincipioAtivo implements Serializable {

    private int id;
    private String nome;

    public PrincipioAtivo(int id, String nome) {
        this.nome = nome;
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
