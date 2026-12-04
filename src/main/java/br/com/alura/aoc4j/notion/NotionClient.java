package br.com.alura.aoc4j.notion;

import br.com.alura.aoc4j.dto.request.*;
import br.com.alura.aoc4j.dto.response.NotionResponse;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.util.List;

public class NotionClient {

    private static final String BASE_API_URL = "https://api.notion.com/v1/blocks/";
    private static final String API_VERSION = System.getenv("NOTION_VERSION");

    private final String notionToken;
    private final String pageId;
    private OkHttpClient httpClient;
    private final ObjectMapper mapper;

    public NotionClient(String token, String id) {
        this.notionToken = token;
        this.pageId = id;
        this.httpClient = new OkHttpClient();
        this.mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public void createNotionToDoItem(String item) {

        // definir o tipo de dado
        MediaType json = MediaType.get("application/json");

        // definir o corpo da requisicao
        NotionRequest requisicao = new NotionRequest(List.of(
                new Child("block", "to_do",
                        new ToDo(List.of(new RichText("text", new Text(item))), false))
        ));

        Headers headers = new Headers.Builder()
                .add("Notion-Version", API_VERSION)
                .add("Authorization", "Bearer " + notionToken)
                .build();

        try {
            System.out.println("[NOTIONCLIENT] - DEBUG - " + mapper.writeValueAsString(requisicao));
            RequestBody body = RequestBody.create(mapper.writeValueAsString(requisicao), json);
            Request request = new Request.Builder()
                    .url(BASE_API_URL + pageId + "/children")
                    .headers(headers)
                    .patch(body)
                    .build();
            Response resp = httpClient.newCall(request).execute();

            if (resp.code() != 200) {
                System.out.println("[NOTIONCLIENT] - ERROR - " + resp.body().string());
                throw new RuntimeException("Erro ao conectar API do Notion");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    public String getAllTasks() {
        Headers headers = new Headers.Builder()
                .add("Notion-Version", API_VERSION)
                .add("Authorization", "Bearer " + notionToken)
                .build();

        Request request = new Request.Builder()
                .url(BASE_API_URL + pageId + "/children")
                .headers(headers)
                .build();

        try (Response resp = httpClient.newCall(request).execute()) {
            assert resp.body() != null;
            String responseBody = resp.body().string();
            NotionResponse notionResp = mapper.readValue(responseBody, NotionResponse.class);

            List<NotionToDoItem> resultadoFinal = notionResp.results().stream().filter(i -> i.type().equals("to_do"))
                    .map(b -> new NotionToDoItem(
                            b.to_do().rich_text().getFirst().text().content(),
                            b.to_do().checked()
                    )).toList();


            return mapper.writeValueAsString(resultadoFinal);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
}
