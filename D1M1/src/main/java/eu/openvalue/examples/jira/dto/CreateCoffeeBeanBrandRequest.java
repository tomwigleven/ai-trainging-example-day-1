package eu.openvalue.examples.jira.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateCoffeeBeanBrandRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Origin is required")
        String origin,

        @NotBlank(message = "Roast level is required")
        String roastLevel,

        List<String> flavorNotes,

        boolean organic
) {
}
