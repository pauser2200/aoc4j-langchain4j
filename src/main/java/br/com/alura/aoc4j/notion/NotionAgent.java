package br.com.alura.aoc4j.notion;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;

public interface NotionAgent {

    public String chat(@MemoryId String userId, @UserMessage String message);
}
