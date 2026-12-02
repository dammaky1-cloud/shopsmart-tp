package com.shopsmart.mapper;

import com.shopsmart.dto.ProduitRequestDTO;
import com.shopsmart.dto.ProduitResponseDTO;
import com.shopsmart.entity.Produit;
import org.springframework.stereotype.Component;

@Component
public class ProduitMapper {
    public Produit toEntity(ProduitRequestDTO dto) {
        Produit entity = new Produit();
        copy(dto, entity);
        return entity;
    }

    public void copy(ProduitRequestDTO dto, Produit entity) {
        entity.setReference(dto.reference());
        entity.setNom(dto.nom());
        entity.setDescription(dto.description());
        entity.setPrix(dto.prix());
        entity.setStock(dto.stock());
        entity.setCategorie(dto.categorie());
    }

    public ProduitResponseDTO toResponse(Produit entity) {
        return new ProduitResponseDTO(entity.getId(), entity.getReference(), entity.getNom(),
                entity.getDescription(), entity.getPrix(), entity.getStock(), entity.getCategorie());
    }
}
