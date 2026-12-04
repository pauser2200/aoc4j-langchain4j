package br.com.paulo.aoc4j.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Block(
        String object,
        String id,
        Parent parent,
        String created_time,
        String last_edited_time,
        UserRef created_by,
        UserRef last_edited_by,
        boolean has_children,
        boolean in_trash,
        String type,
        Paragraph paragraph,

        ToDo to_do
) {
}