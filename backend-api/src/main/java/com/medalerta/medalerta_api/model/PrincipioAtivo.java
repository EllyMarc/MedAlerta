package com.medalerta.medalerta_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "principio_ativo")
public class PrincipioAtivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "principioId")
    private Long principioId;

    @Column(nullable = false, unique = true)
    private String nome;

    public Long getPrincipioId() {
        return principioId;
    }

    public void setPrincipioId(Long principioId) {
        this.principioId = principioId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}