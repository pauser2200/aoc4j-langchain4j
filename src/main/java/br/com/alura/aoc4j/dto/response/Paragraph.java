package br.com.alura.aoc4j.dto.response;

import java.util.List;

public record Paragraph(
        List<RichText> rich_text,
        Object icon,
        String color
) {
}