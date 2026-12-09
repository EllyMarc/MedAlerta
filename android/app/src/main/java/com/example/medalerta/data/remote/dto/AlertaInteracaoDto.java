package com.example.medalerta.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class AlertaInteracaoDto implements Serializable{

        @SerializedName("principioA")
        private String principioA;

        @SerializedName("principioB")
        private String principioB;

        @SerializedName("gravidade")
        private String gravidade; //Grave, moderada, lebve

        @SerializedName("descricao")
        private String descricao;

        public AlertaInteracaoDto(){}

        public AlertaInteracaoDto(String principioA, String principioB,
                                  String gravidade,
                                  String descricao){
            this.gravidade = gravidade;
            this.principioA = principioA;
            this.principioB = principioB;
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }

        public String getPrincipioB() {
            return principioB;
        }

        public void setPrincipioB(String principioB) {
            this.principioB = principioB;
        }

        public String getPrincipioA() {
            return principioA;
        }

        public void setPrincipioA(String principioA) {
            this.principioA = principioA;
        }

        public String getGravidade() {
            return gravidade;
        }

        public void setGravidade(String gravidade) {
            this.gravidade = gravidade;
        }
    }


