package com.shopsmart.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProduitRequestDTO(
        @NotBlank(message = "La référence est obligatoire")
        @Size(max = 30, message = "30 caractères maximum") String reference,
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "150 caractères maximum") String nom,
        @Size(max = 500, message = "500 caractères maximum") String description,
        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "8 chiffres avant la virgule et 2 après au maximum")
        BigDecimal prix,
        @NotNull(message = "Le stock est obligatoire")
        @PositiveOrZero(message = "Le stock doit être positif ou nul") Integer stock,
        @Size(max = 50, message = "50 caractères maximum") String categorie) {
}
