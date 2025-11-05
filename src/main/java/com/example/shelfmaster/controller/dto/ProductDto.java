package com.example.shelfmaster.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "550e8400-e29b-41d4-a716-446655440000")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID id;

    @Schema(example = "Trimmer 1000")
    @NotNull(message = "The name of the product cannot be null")
    private String name;

    @Schema(example = "Power= 1000 W, Colour: Red. Best for outside use.")
    private String description;

    @NotNull(message = "The category ids cannot be null")
    private Set<UUID> categoryIds = new HashSet<>();

    @NotNull(message = "The stock id cannot be null")
    private UUID stockId;
}
