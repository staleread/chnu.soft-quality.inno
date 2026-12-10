package edu.chnu.ratushniak.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ItemRequest(
    @NotBlank String name,
    @NotBlank String code,
    @NotNull @PositiveOrZero @Schema(minimum = "0") Integer quantity) {}
