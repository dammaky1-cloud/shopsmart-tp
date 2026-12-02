package com.shopsmart.dto;

import jakarta.validation.constraints.*;

public record LigneCommandeRequestDTO(
        @NotNull(message = "Le produit est obligatoire")
        @Positive(message = "L’identifiant doit être positif") Long produitId,
        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être strictement positive") Integer quantite) {
}
