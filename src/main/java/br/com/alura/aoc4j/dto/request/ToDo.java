package br.com.alura.aoc4j.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ToDo(
        @JsonProperty("rich_text") List<RichText> richText,
        Boolean checked
) {
}
