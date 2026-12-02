package com.shopsmart.repository;

import com.shopsmart.entity.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
    boolean existsByProduitId(Long produitId);
}
