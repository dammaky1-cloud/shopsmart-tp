package com.shopsmart.mapper;

import com.shopsmart.dto.CommandeResponseDTO;
import com.shopsmart.dto.LigneCommandeResponseDTO;
import com.shopsmart.entity.Client;
import com.shopsmart.entity.Commande;
import com.shopsmart.entity.LigneCommande;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CommandeMapper {
    public CommandeResponseDTO toResponse(Commande commande) {
        List<LigneCommandeResponseDTO> lignes = commande.getLignes().stream()
                .map(this::toLigneResponse)
                .toList();
        BigDecimal total = lignes.stream()
                .map(LigneCommandeResponseDTO::sousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Client client = commande.getClient();
        return new CommandeResponseDTO(commande.getId(), commande.getDateCommande(), commande.getStatut(),
                client.getId(), client.getPrenom() + " " + client.getNom(), lignes, total);
    }

    private LigneCommandeResponseDTO toLigneResponse(LigneCommande ligne) {
        BigDecimal sousTotal = ligne.getPrixUnitaire().multiply(BigDecimal.valueOf(ligne.getQuantite()));
        return new LigneCommandeResponseDTO(ligne.getProduit().getId(), ligne.getProduit().getNom(),
                ligne.getQuantite(), ligne.getPrixUnitaire(), sousTotal);
    }
}
