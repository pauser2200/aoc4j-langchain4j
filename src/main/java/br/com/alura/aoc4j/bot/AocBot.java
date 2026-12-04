package br.com.alura.aoc4j.bot;

import br.com.alura.aoc4j.audio.AudioService;
import br.com.alura.aoc4j.notion.NotionAgent;
import dev.langchain4j.model.openai.OpenAiChatModel;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.apache.commons.lang3.StringUtils;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.IOException;
import java.util.List;

public class AocBot implements LongPollingUpdateConsumer {

    public static final String BOT_TOKEN = System.getenv("TELEGRAN_API_KEY");
    private final TelegramClient client;
    private final NotionAgent agent;
    private final AudioService audioService;

    public AocBot(TelegramClient client, NotionAgent agent) {
        this.client = client;
        this.agent = agent;
        this.audioService = new AudioService();
    }


    @Override
    public void consume(List<Update> updates) {

        if (updates.isEmpty()) {
            return;
        }
        for (Update update : updates) {

            if (!update.hasMessage()) {
                return;
            }
            String userId = update.getMessage().getFrom().getFirstName();
            long chatId = update.getMessage().getChatId();
            String msg = "Mensagem Padrão.";


            if (update.getMessage().hasText()) {
                msg = update.getMessage().getText();
            } else if (update.getMessage().hasVoice()) {
                try {
                    byte[] audio = downloadTelegramAudio(update.getMessage().getVoice().getFileId());
                    System.out.println("[AOCBOT] - DEBUG - Audio tem: " + audio.length + " bytes");

                    msg = audioService.transcricao(audio,"ogg");
                } catch (Exception e) {
                    sendMessage(chatId, "Erro ao tentar transcrever audio.");
                    throw new RuntimeException(e.getMessage());
                }
            }


            sendMessage(chatId, agent.chat(userId, msg));

        }
    }


    private byte[] downloadTelegramAudio(String fileId) throws Exception {
        var getFile = GetFile.builder().fileId(fileId).build();
        var tgFile = client.execute(getFile);
        String url = "https://api.telegram.org/file/bot" + BOT_TOKEN + "/" + tgFile.getFilePath();

        //Client HTTP para download
        var client = new OkHttpClient();
        var request = new Request.Builder().url(url).build();
        try (var response = client.newCall(request).execute()) {
            assert response.body() != null;
            return response.body().bytes();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void sendMessage(long chatID, String msg) {
        try {
            client.execute(SendMessage.builder().chatId(chatID).text(msg).build());
        } catch (TelegramApiException ex) {
            throw new RuntimeException("AOC4J_BOT - Erro: " + ex.getMessage());
        }
    }
}

