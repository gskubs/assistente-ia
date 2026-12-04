# Assistente IA — API de Triagem Técnica e Análise de Feedback

API REST desenvolvida em **Java 21** e **Spring Boot** integrada ao **Google Gemini** via **Spring AI** para automatizar a triagem de chamados de suporte técnico e a análise de sentimento de feedbacks de clientes.

O projeto utiliza **Structured Outputs** para converter respostas de linguagem natural diretamente em `Records` Java tipados, persistindo o histórico em banco de dados relacional com tratamento global de exceções e cobertura de testes automatizados nas camadas de serviço e web.

---

## Tecnologias Utilizadas

* **Linguagem:** Java 21 (Records, Text Blocks)
* **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Bean Validation)
* **Inteligência Artificial:** Spring AI 2.1 (`spring-ai-starter-model-google-genai` / Gemini 3.8 Flash)
* **Banco de Dados:** H2 Database (em memória)
* **Testes Automatizados:** JUnit 5, Mockito (`@ExtendWith`, `@MockitoBean`) e Spring MockMvc (`@WebMvcTest`)
* **Build:** Maven

---

## Arquitetura do Projeto

O código-fonte está organizado por responsabilidade dentro de `src/main/java/com/guilherme/assistente_ia`:

```text
com.guilherme.assistente_ia
├── controller   # Endpoints REST e validação de entrada (@Valid)
├── service      # Integração com ChatClient (Gemini) e regras de negócio
├── repository   # Interfaces Spring Data JPA
├── model        # Entidades JPA (@Entity) persistidas no banco
├── dto          # Records de entrada, saída estruturada da IA e resposta de erro
└── exception    # Tratamento global de exceções (@RestControllerAdvice)
```

---

## Endpoints da API

### 1. Triagem de Chamados Técnicos

* **`POST /triagem`** — Classifica o problema, define o departamento responsável, avalia urgência e sugere uma ação técnica.

**Requisição:**
```json
{
  "solicitante": "Guilherme",
  "descricaoProblema": "O sistema de faturamento travou e ninguém consegue emitir nota fiscal"
}
```

**Resposta (`200 OK`):**
```json
{
  "departamento": "Sistemas / ERP",
  "urgente": true,
  "acaoRecomendada": "Verificar logs do serviço de emissão fiscal e reiniciar o módulo de faturamento"
}
```

* **`GET /triagem/historico`** — Retorna a lista de todas as triagens realizadas e salvas no banco.

---

### 2. Análise de Feedback de Clientes

* **`POST /feedback`** — Avalia o sentimento do comentário e indica se o caso exige retorno da equipe.

**Requisição:**
```json
{
  "cliente": "Guilherme",
  "comentario": "O sistema travou na hora de emitir a nota fiscal e perdi todo o preenchimento"
}
```

**Resposta (`200 OK`):**
```json
{
  "sentimento": "Negativo - O cliente relatou travamento durante a emissão fiscal com perda de dados",
  "precisaResposta": true
}
```

* **`GET /feedback/historico`** — Retorna o histórico completo de feedbacks analisados.

---

## Padronização de Erros

* **`400 Bad Request`:** Retornado automaticamente quando campos obrigatórios (`@NotBlank`) são enviados vazios ou nulos.
* **`503 Service Unavailable`:** Retornado pelo `TratadorDeErros` caso ocorra falha de comunicação ou limite de cota na API externa do Gemini.

---

## Como Executar Localmente

### Pré-requisitos
* JDK 21 instalado
* Uma chave de API válida gerada no [Google AI Studio](https://aistudio.google.com/)

### Passo a passo

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/gskubs/assistente-ia.git
   cd assistente-ia
   ```

2. **Configure a variável de ambiente com a sua chave do Gemini:**
    * **Linux/macOS:**
      ```bash
      export GEMINI_API_KEY=sua_chave_aqui
      ```
    * **Windows (PowerShell):**
      ```powershell
      $env:GEMINI_API_KEY="sua_chave_aqui"
      ```

3. **Execute a aplicação:**
   ```bash
   ./mvnw spring-boot:run
   ```
   A API ficará disponível em `http://localhost:8080`. Você pode testar as rotas diretamente usando o arquivo `testes.http` incluído na raiz do projeto.

4. **Execute a suíte de testes automatizados:**
   ```bash
   ./mvnw test
   ```