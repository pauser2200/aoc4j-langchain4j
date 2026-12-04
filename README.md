# AOC-4J

Sistema de agente de IA desenvolvido em Java 21 que recebe mensagens pelo Telegram, interpreta solicitações em linguagem natural com modelos da OpenAI (via LangChain4j) e gerencia tarefas e blocos em uma página do Notion através da API REST.

## Stack & Especificações Técnicas

### Linguagem e Build
- **Java:** 21 (`maven.compiler.source` / `maven.compiler.target`)
- **Gerenciador de Dependências / Build:** Apache Maven
- **Encoding:** UTF-8

### Dependências Principais
| Tecnologia / Biblioteca | Artefato Maven | Versão | Finalidade |
| :--- | :--- | :--- | :--- |
| **LangChain4j** | `dev.langchain4j:langchain4j` | `1.13.0` | `AiServices`, `ChatMemoryProvider` (`MessageWindowChatMemory`) e `@Tool`s |
| **LangChain4j OpenAI** | `dev.langchain4j:langchain4j-open-ai` | `1.13.0` | Integração com modelos OpenAI (`GPT_4_1`) |
| **TelegramBots Client** | `org.telegram:telegrambots-client` | `10.4.0` | Cliente HTTP (`OkHttpTelegramClient`) para envio de mensagens |
| **TelegramBots LongPolling** | `org.telegram:telegrambots-longpolling` | `10.4.0` | Consumo de atualizações do Telegram via Long Polling |
| **OkHttp** | `com.squareup.okhttp3:okhttp-jvm` | `5.3.2` | Cliente HTTP para chamadas à API REST do Notion |
| **Jackson 3 (BOM & Databind)** | `tools.jackson:jackson-bom` / `tools.jackson.core:jackson-databind` | `3.3.0` | Serialização e desserialização JSON |

---

## Arquitetura do Projeto

```text
src/main/
├── resources/
│   └── agent.md                    # System prompt carregado pelo NotionAgent
└── java/br/com/alura/aoc4j/
    ├── MainClass.java              # Ponto de entrada: configura OpenAI, memória, NotionAgent, Telegram Bot e NotionClient
    ├── bot/
    │   └── AocBot.java             # Consumidor de mensagens do Telegram (LongPollingUpdateConsumer) conectado ao NotionAgent
    ├── notion/
    │   ├── NotionAgent.java        # Interface AiServices do LangChain4j
    │   ├── NotionTools.java        # Ferramentas expostas ao agente para interagir com o Notion
    │   └── NotionClient.java       # Cliente REST para criar tarefas (to_do) e listar blocos filhos no Notion
    └── dto/
        ├── request/                # DTOs de requisição para a API do Notion (Child, NotionRequest, RichText, Text, ToDo)
        └── response/               # DTOs de resposta da API do Notion (NotionResponse, Block, ToDo, Paragraph, RichText, etc.)
```

---

## Variáveis de Ambiente Necessárias

A execução da aplicação requer a definição das seguintes variáveis de ambiente:

| Variável | Descrição |
| :--- | :--- |
| `OPENAI-API-KEY` | Chave de API da OpenAI para o modelo `GPT_4_1` |
| `TELEGRAN_API_KEY` | Token do bot gerado pelo `@BotFather` no Telegram |
| `NOTION_TOKEN` | Token de integração (Internal Integration Secret) do Notion |
| `NOTION_PAGE_ID` | ID da página do Notion onde os blocos/tarefas serão lidos e criados |
| `NOTION_VERSION` | Versão da API do Notion enviada no header `Notion-Version` (ex: `2022-06-28`) |

---

## Funcionalidades Implementadas

1. **Agente LangChain4j (`NotionAgent` + `NotionTools`)**
   - Construído com `AiServices.builder(NotionAgent.class)` usando `OpenAiChatModel` (`GPT_4_1`, `temperature = 0.2`).
   - Memória de conversa configurada com `MessageWindowChatMemory.withMaxMessages(20)`.
   - System prompt carregado a partir de `src/main/resources/agent.md`.
2. **Bot do Telegram (`AocBot`)**
   - Escuta mensagens recebidas via `TelegramBotsLongPollingApplication` e delega o processamento ao `NotionAgent`.
3. **Integração com Notion (`NotionClient`)**
   - `createNotionToDoItem(String item)`: envia requisição `PATCH` para `/v1/blocks/{pageId}/children` criando um bloco `to_do`.
   - `getAllTasks()`: envia requisição `GET` para `/v1/blocks/{pageId}/children` e desserializa a resposta em `NotionResponse` / `Block`.
