package com.shopsmart.repository;

import com.shopsmart.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    boolean existsByReferenceIgnoreCase(String reference);
    boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);
    List<Produit> findByCategorieIgnoreCase(String categorie, Sort sort);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Produit> findLockedById(Long id);
}
