package com.guilherme.assistente_ia;

import com.guilherme.assistente_ia.controller.AssistenteController;
import com.guilherme.assistente_ia.dto.DadosFeedback;
import com.guilherme.assistente_ia.dto.SolicitacaoTriagem;
import com.guilherme.assistente_ia.dto.TriagemChamado;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.guilherme.assistente_ia.service.FeedbackService;
import com.guilherme.assistente_ia.service.TriagemService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssistenteController.class)
class AssistenteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatClient.Builder chatClientBuilder;

    @MockitoBean
    private TriagemService triagemService;

    @MockitoBean
    private FeedbackService feedbackService;

    @Test
    void deveRetornar200QuandoTriagemForValida() throws Exception {
        // Arrange
        TriagemChamado respostaSimulada = new TriagemChamado(
                "Infraestrutura",
                true,
                "Reiniciar o serviço de banco de dados"
        );
        when(triagemService.analisar(any(SolicitacaoTriagem.class))).thenReturn(respostaSimulada);

        String jsonEntrada = """
                {
                  "solicitante": "Guilherme",
                  "descricaoProblema": "Servidor fora do ar"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/triagem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonEntrada))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departamento").value("Infraestrutura"))
                .andExpect(jsonPath("$.urgente").value(true))
                .andExpect(jsonPath("$.acaoRecomendada").value("Reiniciar o serviço de banco de dados"));
    }

    @Test
    void deveRetornar400QuandoCamposObrigatoriosEstiveremEmBranco() throws Exception {
        // Arrange
        String jsonInvalido = """
                {
                  "solicitante": "",
                  "descricaoProblema": ""
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/triagem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.detalhes").isArray());
    }

    @Test
    void deveRetornar503QuandoServicoExternoFalhar() throws Exception {
        // Arrange
        when(feedbackService.coletar(any(DadosFeedback.class)))
                .thenThrow(new RuntimeException("Falha na comunicação com o Gemini"));

        String jsonFeedback = """
                {
                  "cliente": "Guilherme",
                  "comentario": "O sistema apresentou lentidão"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonFeedback))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").value("Serviço temporariamente indisponível"))
                .andExpect(jsonPath("$.detalhes[0]").value("Falha na comunicação com o Gemini"));
    }
}