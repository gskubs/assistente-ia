package com.guilherme.assistente_ia;

import com.guilherme.assistente_ia.dto.AnaliseFeedback;
import com.guilherme.assistente_ia.dto.DadosFeedback;
import com.guilherme.assistente_ia.model.FeedbackRegistro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import com.guilherme.assistente_ia.repository.FeedbackRepository;
import com.guilherme.assistente_ia.service.FeedbackService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private FeedbackRepository repository;

    private FeedbackService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackService(chatClientBuilder, repository);
    }

    @Test
    void deveAnalisarESalvarFeedbackComSucesso() {
        // Arrange (Preparar)
        DadosFeedback entrada = new DadosFeedback("Guilherme", "O sistema travou ao emitir nota");
        AnaliseFeedback respostaSimuladaIA = new AnaliseFeedback("Negativo - travamento na emissão", true);

        when(chatClientBuilder.build()
                .prompt()
                .system(anyString())
                .user(anyString())
                .call()
                .entity(AnaliseFeedback.class))
                .thenReturn(respostaSimuladaIA);

        // Act (Agir)
        AnaliseFeedback resultado = service.coletar(entrada);

        // Assert (Verificar)
        assertNotNull(resultado);
        assertEquals("Negativo - travamento na emissão", resultado.sentimento());
        assertTrue(resultado.precisaResposta());
        verify(repository, times(1)).save(any(FeedbackRegistro.class));
    }

    @Test
    void deveListarHistoricoDeFeedbacks() {
        // Arrange
        FeedbackRegistro registro1 = new FeedbackRegistro("Guilherme", "Ótimo sistema", "Positivo", false);
        when(repository.findAll()).thenReturn(List.of(registro1));

        // Act
        List<FeedbackRegistro> historico = service.listarHistorico();

        // Assert
        assertEquals(1, historico.size());
        assertEquals("Guilherme", historico.get(0).getCliente());
        verify(repository, times(1)).findAll();
    }
}

