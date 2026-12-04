package com.guilherme.assistente_ia.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class TriagemRegistro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String solicitante;
    private String descricaoProblema;
    private String departamento;
    private boolean urgente;
    private String acaoRecomendada;

            public TriagemRegistro() {
            }

    public TriagemRegistro(String solicitante, String descricaoProblema, String departamento, boolean urgente, String acaoRecomendada) {
        this.solicitante = solicitante;
        this.descricaoProblema = descricaoProblema;
        this.departamento = departamento;
        this.urgente = urgente;
        this.acaoRecomendada = acaoRecomendada;
    }

    public Long getId() {return id; }

    public String getSolicitante() {return solicitante; }
    public String getDescricaoProblema() {return descricaoProblema;  }
    public String getDepartamento() {return departamento; }
    public boolean isUrgente() {return urgente;  }
    public String getAcaoRecomendada() {return acaoRecomendada; }

}

