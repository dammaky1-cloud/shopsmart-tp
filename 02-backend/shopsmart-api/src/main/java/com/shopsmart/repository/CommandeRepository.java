package com.shopsmart.repository;

import com.shopsmart.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    boolean existsByClientId(Long clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Commande> findLockedById(Long id);
}
