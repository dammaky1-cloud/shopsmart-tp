package com.shopsmart.dto;

import com.shopsmart.entity.StatutCommande;
import jakarta.validation.constraints.NotNull;

public record StatutRequestDTO(@NotNull(message = "Le statut est obligatoire") StatutCommande statut) {
}
