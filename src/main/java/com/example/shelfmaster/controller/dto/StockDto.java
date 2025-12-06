package com.example.shelfmaster.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockDto {
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "550e8400-e29b-41d4-a716-446655440000")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID id;
    @Schema(description = "C4, Line 8")
    @NotNull(message = "The warehouse sector cannot be null")
    private String warehouseSector;
    @Schema(description = "The quantity of the stock")
    @NotNull(message = "The quantity of the stock cannot be null")
    private int quantity;
//    @NotNull(message = "The product id cannot be null")
    private UUID productId;
}
