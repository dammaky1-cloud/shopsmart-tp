package com.shopsmart.service;

import com.shopsmart.dto.CommandeRequestDTO;
import com.shopsmart.dto.CommandeResponseDTO;
import com.shopsmart.dto.LigneCommandeRequestDTO;
import com.shopsmart.entity.Client;
import com.shopsmart.entity.Commande;
import com.shopsmart.entity.LigneCommande;
import com.shopsmart.entity.Produit;
import com.shopsmart.entity.StatutCommande;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.exception.StockInsuffisantException;
import com.shopsmart.mapper.CommandeMapper;
import com.shopsmart.repository.ClientRepository;
import com.shopsmart.repository.CommandeRepository;
import com.shopsmart.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class CommandeService {
    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final CommandeMapper mapper;

    public CommandeService(CommandeRepository commandeRepository, ClientRepository clientRepository,
                           ProduitRepository produitRepository, CommandeMapper mapper) {
        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
        this.mapper = mapper;
    }

    public List<CommandeResponseDTO> findAll() {
        return commandeRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public CommandeResponseDTO findById(Long id) {
        return commandeRepository.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> commandeIntrouvable(id));
    }

    @Transactional
    public CommandeResponseDTO create(CommandeRequestDTO dto) {
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + dto.clientId()));
        Map<Long, Produit> produits = verrouillerProduits(dto.lignes().stream()
                .map(LigneCommandeRequestDTO::produitId));
        Commande commande = new Commande();
        commande.setClient(client);
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatut(StatutCommande.EN_ATTENTE);

        for (LigneCommandeRequestDTO demande : dto.lignes()) {
            Produit produit = produits.get(demande.produitId());
            int quantite = demande.quantite();
            if (produit.getStock() < quantite) {
                throw new StockInsuffisantException("Stock insuffisant pour le produit " + produit.getReference());
            }
            produit.setStock(produit.getStock() - quantite);

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(quantite);
            ligne.setPrixUnitaire(produit.getPrix());
            commande.addLigne(ligne);
        }
        return mapper.toResponse(commandeRepository.save(commande));
    }

    @Transactional
    public CommandeResponseDTO changerStatut(Long id, StatutCommande cible) {
        Commande commande = commandeRepository.findLockedById(id)
                .orElseThrow(() -> commandeIntrouvable(id));
        if (!commande.getStatut().peutPasserA(cible)) {
            throw new BusinessException("Transition interdite : " + commande.getStatut() + " vers " + cible);
        }
        if (cible == StatutCommande.ANNULEE) {
            restituerStock(commande);
        }
        commande.setStatut(cible);
        return mapper.toResponse(commande);
    }

    private void restituerStock(Commande commande) {
        Map<Long, Produit> produits = verrouillerProduits(commande.getLignes().stream()
                .map(ligne -> ligne.getProduit().getId()));
        for (LigneCommande ligne : commande.getLignes()) {
            Produit produit = produits.get(ligne.getProduit().getId());
            long stockRestitue = (long) produit.getStock() + ligne.getQuantite();
            if (stockRestitue > Integer.MAX_VALUE) {
                throw new BusinessException("La restitution dépasse le stock maximal pour " + produit.getReference());
            }
            produit.setStock((int) stockRestitue);
        }
    }

    private Map<Long, Produit> verrouillerProduits(Stream<Long> identifiants) {
        // Un ordre stable évite que deux commandes verrouillent les mêmes produits en sens inverse.
        Map<Long, Produit> produits = new HashMap<>();
        for (Long id : identifiants.distinct().sorted().toList()) {
            Produit produit = produitRepository.findLockedById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
            produits.put(id, produit);
        }
        return produits;
    }

    private ResourceNotFoundException commandeIntrouvable(Long id) {
        return new ResourceNotFoundException("Commande introuvable : " + id);
    }
}
