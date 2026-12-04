package com.guilherme.assistente_ia.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // Avisa ao Spring que esta classe vira uma tabela no banco
public class FeedbackRegistro {
    @Id // Chave primária da tabela
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o ID sozinho (1, 2, 3...)
    private Long id;

    private String cliente;
    private String comentario;
    private String sentimento;
    private boolean precisaResposta;

    // O JPA exige um construtor vazio para conseguir ler os dados do banco depois
    public FeedbackRegistro() {
    }

    // Construtor que você vai usar para criar um registro novo antes de salvar
    public FeedbackRegistro(String cliente, String comentario, String sentimento, boolean precisaResposta) {
        this.cliente = cliente;
        this.comentario = comentario;
        this.sentimento = sentimento;
        this.precisaResposta = precisaResposta;
    }

    // Getters: permitem que o Spring transforme esta classe em JSON no GET /historico
    public Long getId() { return id; }
    public String getCliente() { return cliente; }
    public String getComentario() { return comentario; }
    public String getSentimento() { return sentimento; }
    public boolean isPrecisaResposta() { return precisaResposta; }

}
