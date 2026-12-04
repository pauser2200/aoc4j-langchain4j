package br.com.paulo.aoc4j.dto.response;

import java.util.List;

public record NotionResponse(
        String object,
        List<Block> results,
        String next_cursor,
        boolean has_more,
        String type,
        BlockMetadata block,
        String developer_survey,
        String request_id
) {
}