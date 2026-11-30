package edu.chnu.ratushniak.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Client input for creating or updating an item. The ID is never taken from the body. */
public record ItemRequest(
    @NotBlank String name, @NotBlank String code, @NotNull @PositiveOrZero Integer quantity) {}
