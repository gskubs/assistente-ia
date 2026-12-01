package com.guilherme.assistente_ia;

import com.google.genai.Chat;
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

    public AnaliseFeedback coletar (DadosFeedback dados) {
        AnaliseFeedback analise = new AnaliseFeedback(
                "Positivo - feedback de " + dados.cliente() + ": " + dados.comentario(),
                false
        );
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
