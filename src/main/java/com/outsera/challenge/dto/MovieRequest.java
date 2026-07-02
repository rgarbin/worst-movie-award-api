package com.outsera.challenge.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MovieRequest(

        @NotNull(message = "year is required")
        @Min(value = 1900, message = "year must be greater than or equal to 1900")
        @Max(value = 2100, message = "year must be less than or equal to 2100")
        Integer year,

        @NotBlank(message = "title is required")
        String title,

        @NotBlank(message = "studios is required")
        String studios,

        @NotBlank(message = "producers is required")
        String producers,

        @NotNull(message = "winner is required")
        Boolean winner
) {}
