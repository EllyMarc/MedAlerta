package com.example.medalerta.model;

import java.io.Serializable;

public class AlertaInteracao implements Serializable {
    private String farmacoA;
    private String farmacoB;
    private String gravidade; //alta, leve, moderada
    private String descricao;

    public AlertaInteracao (String farmacoA, String farmacoB, String gravidade,
                            String descricao){
        this.descricao = descricao;
        this.farmacoA = farmacoA;
        this.farmacoB = farmacoB;
        this.gravidade = gravidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getGravidade() {

        return gravidade;
    }

    public void setGravidade(String gravidade) {

        this.gravidade = gravidade;
    }

    public String getFarmacoB() {

        return farmacoB;
    }

    public void setFarmacoB(String farmacoB) {

        this.farmacoB = farmacoB;
    }

    public String getFarmacoA() {

        return farmacoA;
    }

    public void setFarmacoA(String farmacoA) {

        this.farmacoA = farmacoA;
    }
}