package com.shopsmart.dto;

import jakarta.validation.constraints.*;

public record ClientRequestDTO(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "100 caractères maximum") String nom,
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100, message = "100 caractères maximum") String prenom,
        @NotBlank(message = "L’email est obligatoire")
        @Email(message = "L’email doit être valide")
        @Size(max = 150, message = "150 caractères maximum") String email,
        @Size(max = 20, message = "20 caractères maximum") String telephone) {
}
