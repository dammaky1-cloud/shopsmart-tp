package com.shopsmart.service;

import com.shopsmart.dto.ProduitRequestDTO;
import com.shopsmart.dto.ProduitResponseDTO;
import com.shopsmart.entity.Produit;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.mapper.ProduitMapper;
import com.shopsmart.repository.LigneCommandeRepository;
import com.shopsmart.repository.ProduitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProduitService {
    private final ProduitRepository produitRepository;
    private final LigneCommandeRepository ligneRepository;
    private final ProduitMapper mapper;

    public ProduitService(ProduitRepository produitRepository, LigneCommandeRepository ligneRepository,
                          ProduitMapper mapper) {
        this.produitRepository = produitRepository;
        this.ligneRepository = ligneRepository;
        this.mapper = mapper;
    }

    public List<ProduitResponseDTO> findAll(String categorie) {
        Sort sort = Sort.by("nom");
        List<Produit> produits = categorie == null || categorie.isBlank()
                ? produitRepository.findAll(sort)
                : produitRepository.findByCategorieIgnoreCase(categorie.strip(), sort);
        return produits.stream().map(mapper::toResponse).toList();
    }

    public ProduitResponseDTO findById(Long id) {
        return produitRepository.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> produitIntrouvable(id));
    }

    @Transactional
    public ProduitResponseDTO create(ProduitRequestDTO dto) {
        verifierPrixEtStock(dto);
        if (produitRepository.existsByReferenceIgnoreCase(dto.reference())) {
            throw new BusinessException("Un produit avec cette référence existe déjà");
        }
        return mapper.toResponse(produitRepository.save(mapper.toEntity(dto)));
    }

    @Transactional
    public ProduitResponseDTO update(Long id, ProduitRequestDTO dto) {
        Produit produit = verrouillerProduit(id);
        verifierPrixEtStock(dto);
        if (produitRepository.existsByReferenceIgnoreCaseAndIdNot(dto.reference(), id)) {
            throw new BusinessException("Un produit avec cette référence existe déjà");
        }
        mapper.copy(dto, produit);
        return mapper.toResponse(produit);
    }

    @Transactional
    public void delete(Long id) {
        Produit produit = verrouillerProduit(id);
        if (ligneRepository.existsByProduitId(id)) {
            throw new BusinessException("Ce produit figure dans une commande et ne peut pas être supprimé");
        }
        produitRepository.delete(produit);
    }

    private Produit verrouillerProduit(Long id) {
        return produitRepository.findLockedById(id).orElseThrow(() -> produitIntrouvable(id));
    }

    private ResourceNotFoundException produitIntrouvable(Long id) {
        return new ResourceNotFoundException("Produit introuvable : " + id);
    }

    private void verifierPrixEtStock(ProduitRequestDTO dto) {
        if (dto.prix() == null || dto.prix().signum() <= 0) {
            throw new BusinessException("Le prix doit être strictement positif");
        }
        if (dto.stock() == null || dto.stock() < 0) {
            throw new BusinessException("Le stock doit être positif ou nul");
        }
    }
}
