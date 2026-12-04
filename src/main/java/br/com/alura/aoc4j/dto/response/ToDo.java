package br.com.alura.aoc4j.dto.response;

import java.util.List;

public record ToDo(
        List<RichText> rich_text,
        boolean checked,
        String color
) {
}