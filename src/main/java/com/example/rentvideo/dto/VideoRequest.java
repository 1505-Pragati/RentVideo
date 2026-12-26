package com.example.rentvideo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VideoRequest(
        @NotBlank String title,
        @NotBlank String director,
        @NotBlank String genre,
        @NotNull Boolean available) {
}
