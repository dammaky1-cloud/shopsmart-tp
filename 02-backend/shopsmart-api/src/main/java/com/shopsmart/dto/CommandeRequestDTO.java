package com.shopsmart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CommandeRequestDTO(
        @NotNull(message = "Le client est obligatoire")
        @Positive(message = "L’identifiant doit être positif") Long clientId,
        @NotEmpty(message = "La commande doit comporter au moins une ligne")
        List<@NotNull(message = "La ligne est obligatoire") @Valid LigneCommandeRequestDTO> lignes) {
}
