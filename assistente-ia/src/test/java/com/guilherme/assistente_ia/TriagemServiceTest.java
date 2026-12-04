package com.guilherme.assistente_ia;

import com.guilherme.assistente_ia.dto.SolicitacaoTriagem;
import com.guilherme.assistente_ia.dto.TriagemChamado;
import com.guilherme.assistente_ia.model.TriagemRegistro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import com.guilherme.assistente_ia.repository.TriagemRepository;
import com.guilherme.assistente_ia.service.TriagemService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriagemServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private TriagemRepository repository;

    private TriagemService service;

    @BeforeEach
    void setUp() {
        service = new TriagemService(chatClientBuilder, repository);
    }

    @Test
    void deveAnalisarESalvarTriagemComSucesso() {
        // Arrange (Preparar)
        SolicitacaoTriagem entrada = new SolicitacaoTriagem("Guilherme", "O sistema travou ao emitir nota");
        TriagemChamado respostaSimuladaIA = new TriagemChamado("Suporte N2", true, "Reiniciar o Servidor");

        when(chatClientBuilder.build()
                .prompt()
                .system(anyString())
                .user(anyString())
                .call()
                .entity(TriagemChamado.class))
                .thenReturn(respostaSimuladaIA);

        // Act (Agir)
        TriagemChamado resultado = service.analisar(entrada);

        // Assert (Verificar)
        assertNotNull(resultado);
        assertEquals("Suporte N2", resultado.departamento(), resultado.acaoRecomendada());
        assertTrue(resultado.urgente());
        verify(repository, times(1)).save(any(TriagemRegistro.class));
    }

    @Test
    void deveListarHistoricoDeTriagem() {
        // Arrange
        TriagemRegistro registro1 = new TriagemRegistro("Guilherme", "Travou a emissão de NFs", "Contabil", false, "Reiniciar todo o sistema!!");
        when(repository.findAll()).thenReturn(List.of(registro1));

        // Act
        List<TriagemRegistro> historico = service.listarHistorico();

        // Assert
        assertEquals(1, historico.size());
        assertEquals("Guilherme", historico.get(0).getSolicitante());
        assertEquals("Travou a emissão de NFs", historico.get(0).getDescricaoProblema());
        verify(repository, times(1)).findAll();
    }
}