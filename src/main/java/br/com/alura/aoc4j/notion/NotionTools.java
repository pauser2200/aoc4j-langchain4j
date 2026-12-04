package br.com.alura.aoc4j.notion;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

public class NotionTools {


    private final NotionClient  notionClient;

    public NotionTools(NotionClient notionClient) {
        this.notionClient = notionClient;
    }

    @Tool("Cria um novo item dentro da respectiva pagina como uma nova tarefa ")
    public void criarItem(@P("Descrição do item a ser inserido na lista de TODO") String item){
        notionClient.createNotionToDoItem(item);
    }

    @Tool("Recupera toda lista de tarefas existentes na página ")
    public String recuperarTarefas() {
        return notionClient.getAllTasks();
    }
}
