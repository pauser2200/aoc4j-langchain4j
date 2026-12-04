package br.com.alura.aoc4j.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Child(
        String object,
        String type,
        @JsonProperty("to_do") ToDo toDo
) {
}
