package com.medalerta.medalerta_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "MEDICAMENTOS")
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medId")
    private Long medId;

    @Column(nullable = false)
    private String nome;

    @ManyToOne
    @JoinColumn(name = "principioId", nullable = false)
    private PrincipioAtivo principioAtivo;

    private String classe;

    public Long getMedId() {
        return medId;
    }

    public void setMedId(Long medId) {
        this.medId = medId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public PrincipioAtivo getPrincipioAtivo() {
        return principioAtivo;
    }

    public void setPrincipioAtivo(PrincipioAtivo principioAtivo) {
        this.principioAtivo = principioAtivo;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }
}
