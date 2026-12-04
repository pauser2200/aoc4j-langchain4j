package br.com.alura.aoc4j;

import br.com.alura.aoc4j.bot.AocBot;
import br.com.alura.aoc4j.notion.NotionAgent;
import br.com.alura.aoc4j.notion.NotionClient;
import br.com.alura.aoc4j.notion.NotionTools;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModelName;
import dev.langchain4j.service.AiServices;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Objects;

public class MainClass {
    public static void main(String[] args) throws Exception{
        System.out.println("AOC4J - initialiing...");


        final String OPENIA_API_KEY = System.getenv("OPENAI-API-KEY");
        final String TELEGRAM_TOKEN = System.getenv("TELEGRAN_API_KEY");
        final String NOTION_TOKEN = System.getenv("NOTION_TOKEN");
        final String NOTION_PAGE_ID = System.getenv("NOTION_PAGE_ID");

        OpenAiChatModel chat = OpenAiChatModel.builder()
                .apiKey(OPENIA_API_KEY)
                .modelName(OpenAiChatModelName.GPT_4_1)
                .temperature(0.2)
                .build();



        TelegramClient telegramClient = new  OkHttpTelegramClient(TELEGRAM_TOKEN);
        TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication();
        NotionClient notionClient = new NotionClient(NOTION_TOKEN, NOTION_PAGE_ID);


        // vou criar meu agente de software Langchain4j
        String systemPrompt = new String(Objects.requireNonNull(MainClass.class.getResourceAsStream("/agent.md")).readAllBytes());
        NotionTools tolls = new NotionTools(notionClient);
        //Cria uma memória com 20 frases.
        ChatMemoryProvider memoryProvider = memoriId -> MessageWindowChatMemory.withMaxMessages(20);
        NotionAgent notionAgent = AiServices.builder(NotionAgent.class)
                .chatModel(chat)
                .tools(tolls)
                .chatMemoryProvider(memoryProvider)
                .systemMessageProvider(prompt -> systemPrompt)
                .build();



        AocBot bot = new AocBot(telegramClient, notionAgent);
        try {
           app.registerBot(TELEGRAM_TOKEN, bot);
        } catch (TelegramApiException ex) {
           throw new RuntimeException("Erro na inicialiação! " + ex.getMessage());
       }

    }
}