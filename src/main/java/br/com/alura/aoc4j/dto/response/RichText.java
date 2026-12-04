package br.com.alura.aoc4j.dto.response;

public record RichText(
        String type,
        TextContent text,
        Annotations annotations,
        String plain_text,
        String href
) {
}