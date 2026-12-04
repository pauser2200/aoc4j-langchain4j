package br.com.paulo.aoc4j.audio;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.util.Map;
import java.util.Objects;

public class AudioService {

    private static final String WHISPER_URL = "https://api.openai.com/v1/audio/transcriptions";
    String API_KEY =  System.getenv("OPENAI-API-KEY");


    public String transcricao(byte[] audioByte, String extencao) throws Exception {
        var client = new OkHttpClient();
        ObjectMapper mapper = new ObjectMapper();
        try (var resp = client.newCall(montarRequisicao(audioByte, extencao)).execute()) {
            if (resp.code() != 200) {
                throw new RuntimeException("Erro ao transcrever...");
            }

            var body = resp.body().string();
            var resultado = mapper.readValue(body, Map.class);


            return Objects.nonNull(resultado.get("text")) ? resultado.get("text").toString() : null;
        }
    }

    private  Request montarRequisicao(byte[] audioByte, String extencao) {
        return new Request.Builder()
                .url(WHISPER_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(montarMultipart(audioByte, extencao))
                .build();
    }

    private MultipartBody montarMultipart(byte[] audioByte, String extencao) {
        return  new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("model", "whisper-1")
                .addFormDataPart("language", "pt")
                .addFormDataPart("file", "audio." + extencao,
                        RequestBody.create(audioByte, MediaType.get("audio/" + extencao)))
                .build();
    }
}
