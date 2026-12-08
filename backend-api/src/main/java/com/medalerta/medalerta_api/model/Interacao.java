package com.medalerta.medalerta_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "interacoes")
public class Interacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interId")
    private Long interId;

    @ManyToOne
    @JoinColumn(name = "principio_a", nullable = false)
    private PrincipioAtivo principioA;

    @ManyToOne
    @JoinColumn(name = "principio_b", nullable = false)
    private PrincipioAtivo principioB;

    @Column(nullable = false)
    private String gravidade;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    public Long getInterId() {
        return interId;
    }

    public void setInterId(Long interId) {
        this.interId = interId;
    }

    public PrincipioAtivo getPrincipioA() {
        return principioA;
    }

    public void setPrincipioA(PrincipioAtivo principioA) {
        this.principioA = principioA;
    }

    public PrincipioAtivo getPrincipioB() {
        return principioB;
    }

    public void setPrincipioB(PrincipioAtivo principioB) {
        this.principioB = principioB;
    }

    public String getGravidade() {
        return gravidade;
    }

    public void setGravidade(String gravidade) {
        this.gravidade = gravidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}