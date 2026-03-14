package eu.openvalue.examples.jira.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CoffeeBeanBrandResponse(
        Long id,
        String name,
        String origin,
        String roastLevel,
        List<String> flavorNotes,
        boolean organic,
        LocalDateTime createdAt
) {
}
