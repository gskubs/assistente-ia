package com.guilherme.assistente_ia.service;

import com.guilherme.assistente_ia.dto.SolicitacaoTriagem;
import com.guilherme.assistente_ia.dto.TriagemChamado;
import com.guilherme.assistente_ia.model.TriagemRegistro;
import com.guilherme.assistente_ia.repository.TriagemRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TriagemService {

    private final ChatClient chatClient;
    private final TriagemRepository repository;

    public TriagemService(ChatClient.Builder builder, TriagemRepository repository) {
        this.chatClient = builder.build();
        this.repository = repository;
    }
    public TriagemChamado analisar(SolicitacaoTriagem dados) {
        TriagemChamado resultado = chatClient.prompt()
                .system("Você é um especialista em triagem de chamados técnicos. Analise o problema e defina o departamento responsável, se o caso é urgente (true ou false) e a ação recomendada.")
                .user("Solicitante: " + dados.solicitante() + " | Descrição do problema: " + dados.descricaoProblema())
                .call()
                .entity(TriagemChamado.class);

                TriagemRegistro registro = new TriagemRegistro(
                       dados.solicitante(),
                       dados.descricaoProblema(),
                        resultado.departamento(),
                        resultado.urgente(),
                        resultado.acaoRecomendada()

                );
                repository.save(registro);
                return resultado;

        // Código real com Gemini (mantido comentado para poupar cota):
        // return chatClient.prompt()
        //         .system("Você é um analista de suporte. Classifique o chamado informando o departamento responsável, se é urgente e a primeira ação recomendada.")
        //         .user("Solicitante: " + dados.solicitante() + " | Problema: " + dados.descricaoProblema())
        //         .call()
        //         .entity(TriagemChamado.class);

    }
    public List<TriagemRegistro> listarHistorico() {
        return repository.findAll();
    }
}