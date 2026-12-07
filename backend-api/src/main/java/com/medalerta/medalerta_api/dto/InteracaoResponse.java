package com.medalerta.medalerta_api.dto;

public class InteracaoResponse {

    private String principioA;
    private String principioB;
    private String gravidade;
    private String descricao;

    public InteracaoResponse(String principioA, String principioB, String gravidade, String descricao) {
        this.principioA = principioA;
        this.principioB = principioB;
        this.gravidade = gravidade;
        this.descricao = descricao;
    }

    public String getPrincipioA() {
        return principioA;
    }

    public String getPrincipioB() {
        return principioB;
    }

    public String getGravidade() {
        return gravidade;
    }

    public String getDescricao() {
        return descricao;
    }
}