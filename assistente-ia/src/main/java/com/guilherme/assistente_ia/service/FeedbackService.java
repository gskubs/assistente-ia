package com.guilherme.assistente_ia.service;

import com.guilherme.assistente_ia.dto.AnaliseFeedback;
import com.guilherme.assistente_ia.dto.DadosFeedback;
import com.guilherme.assistente_ia.model.FeedbackRegistro;
import com.guilherme.assistente_ia.repository.FeedbackRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {
    private final ChatClient chatClient;
    private final FeedbackRepository repository;
    public FeedbackService(ChatClient.Builder builder, FeedbackRepository feedbackRepository) {
        this.chatClient = builder.build();
        this.repository = feedbackRepository;
    }

    public AnaliseFeedback coletar(DadosFeedback dados) {
        AnaliseFeedback analise = chatClient.prompt()
                .system("Você é um especialista em experiência do cliente. Analise o comentário recebido, classifique o sentimento (Positivo, Neutro ou Negativo) com um breve resumo e defina se precisa de resposta da equipe (true para reclamações, problemas técnicos ou dúvidas; false para elogios simples).")
                .user("Cliente: " + dados.cliente() + " | Comentário: " + dados.comentario())
                .call()
                .entity(AnaliseFeedback.class);

            FeedbackRegistro registro = new FeedbackRegistro(
                    dados.cliente(),
                    dados.comentario(),
                    analise.sentimento(),
                    analise.precisaResposta()
            );
            repository.save(registro);
            return analise;
    }
    public List<FeedbackRegistro> listarHistorico() {
        return repository.findAll();
    }


}
