package br.com.paulo.aoc4j.dto.request;
import java.util.List;

public record NotionRequest(
        List<Child> children
) {


}