package br.com.alura.aoc4j.dto.response;

public record Annotations(
        boolean bold,
        boolean italic,
        boolean strikethrough,
        boolean underline,
        boolean code,
        String color
) {
}