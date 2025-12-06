package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.LigneCommande;
import com.elmarche.elmarche.model.Commande;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.repository.LigneCommandeRepository;
import com.elmarche.elmarche.repository.CommandeRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneCommandeService {

    private final LigneCommandeRepository ligneRepository;
    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository;

    /**
     * Create a new ligne commande
     * Automatically calculates prixLigne = qteCmde * produit.prix
     */
    public LigneCommande createLigneCommande(LigneCommande ligne) {
        // Validate commande exists
        if (ligne.getCommande() == null || ligne.getCommande().getNumCmd() == null) {
            throw new IllegalArgumentException("La commande est obligatoire");
        }

        Commande commande = commandeRepository.findById(ligne.getCommande().getNumCmd())
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée"));

        // Validate produit exists
        if (ligne.getProduit() == null || ligne.getProduit().getNumPd() == null) {
            throw new IllegalArgumentException("Le produit est obligatoire");
        }

        Produit produit = produitRepository.findById(ligne.getProduit().getNumPd())
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));

        // Validate quantity
        if (ligne.getQteCmde() == null || ligne.getQteCmde() <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }

        // Set relationships
        ligne.setCommande(commande);
        ligne.setProduit(produit);

        // Calculate prixLigne automatically
        if (produit.getPrix() != null) {
            ligne.setPrixLigne(ligne.getQteCmde() * produit.getPrix());
        } else {
            throw new IllegalArgumentException("Le produit doit avoir un prix défini");
        }

        return ligneRepository.save(ligne);
    }

    /**
     * Create a ligne commande with IDs (more convenient)
     */
    public LigneCommande createLigneCommande(Long commandeId, Long produitId, Integer quantity) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'ID: " + commandeId));

        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }

        if (produit.getPrix() == null) {
            throw new IllegalArgumentException("Le produit doit avoir un prix défini");
        }

        LigneCommande ligne = LigneCommande.builder()
                .commande(commande)
                .produit(produit)
                .qteCmde(quantity)
                .prixLigne(quantity * produit.getPrix())
                .build();

        return ligneRepository.save(ligne);
    }

    /**
     * Get all lignes commande
     */
    @Transactional(readOnly = true)
    public List<LigneCommande> getAllLignesCommande() {
        return ligneRepository.findAll();
    }

    /**
     * Get ligne commande by ID
     */
    @Transactional(readOnly = true)
    public Optional<LigneCommande> getLigneCommandeById(Long id) {
        return ligneRepository.findById(id);
    }

    /**
     * Get ligne commande by ID or throw exception
     */
    @Transactional(readOnly = true)
    public LigneCommande getLigneCommandeByIdOrThrow(Long id) {
        return ligneRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ligne commande non trouvée avec l'ID: " + id));
    }

    /**
     * Get all lignes for a specific commande
     */
    @Transactional(readOnly = true)
    public List<LigneCommande> getLignesByCommandeId(Long commandeId) {
        return ligneRepository.findByCommandeNumCmd(commandeId);
    }

    /**
     * Get all lignes for a specific product
     */
    @Transactional(readOnly = true)
    public List<LigneCommande> getLignesByProduitId(Long produitId) {
        return ligneRepository.findByProduitNumPd(produitId);
    }

    /**
     * Find a specific ligne by commande and produit
     */
    @Transactional(readOnly = true)
    public Optional<LigneCommande> findByCommandeAndProduit(Long commandeId, Long produitId) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée"));
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));

        return ligneRepository.findByCommandeAndProduit(commande, produit);
    }

    /**
     * Update a ligne commande
     * Recalculates prixLigne if quantity or product changes
     */
    public LigneCommande updateLigneCommande(Long id, LigneCommande updatedLigne) {
        LigneCommande existingLigne = getLigneCommandeByIdOrThrow(id);

        boolean needsRecalculation = false;

        // Update quantity
        if (updatedLigne.getQteCmde() != null && updatedLigne.getQteCmde() > 0) {
            existingLigne.setQteCmde(updatedLigne.getQteCmde());
            needsRecalculation = true;
        }

        // Update produit if provided
        if (updatedLigne.getProduit() != null && updatedLigne.getProduit().getNumPd() != null) {
            Produit newProduit = produitRepository.findById(updatedLigne.getProduit().getNumPd())
                    .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));
            existingLigne.setProduit(newProduit);
            needsRecalculation = true;
        }

        // Recalculate price if needed
        if (needsRecalculation) {
            if (existingLigne.getProduit().getPrix() == null) {
                throw new IllegalArgumentException("Le produit doit avoir un prix défini");
            }
            existingLigne.setPrixLigne(existingLigne.getQteCmde() * existingLigne.getProduit().getPrix());
        }

        return ligneRepository.save(existingLigne);
    }

    /**
     * Update quantity only (simpler method)
     */
    public LigneCommande updateQuantity(Long id, Integer newQuantity) {
        if (newQuantity == null || newQuantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }

        LigneCommande ligne = getLigneCommandeByIdOrThrow(id);
        ligne.setQteCmde(newQuantity);

        if (ligne.getProduit().getPrix() == null) {
            throw new IllegalArgumentException("Le produit doit avoir un prix défini");
        }

        ligne.setPrixLigne(newQuantity * ligne.getProduit().getPrix());

        return ligneRepository.save(ligne);
    }

    /**
     * Delete a ligne commande by ID
     */
    public void deleteLigneCommande(Long id) {
        if (!ligneRepository.existsById(id)) {
            throw new IllegalArgumentException("Ligne commande non trouvée avec l'ID: " + id);
        }
        ligneRepository.deleteById(id);
    }

    /**
     * Calculate total price for a commande
     */
    @Transactional(readOnly = true)
    public Double calculateTotalForCommande(Long commandeId) {
        Double total = ligneRepository.calculateTotalForCommande(commandeId);
        return total != null ? total : 0.0;
    }

    /**
     * Calculate total quantity for a commande
     */
    @Transactional(readOnly = true)
    public Integer calculateTotalQuantityForCommande(Long commandeId) {
        Integer total = ligneRepository.calculateTotalQuantityForCommande(commandeId);
        return total != null ? total : 0;
    }

    /**
     * Get total quantity sold for a product
     */
    @Transactional(readOnly = true)
    public Integer getTotalQuantitySoldForProduct(Long produitId) {
        Integer total = ligneRepository.getTotalQuantitySoldForProduct(produitId);
        return total != null ? total : 0;
    }

    /**
     * Check if ligne commande exists by ID
     */
    @Transactional(readOnly = true)
    public boolean ligneCommandeExists(Long id) {
        return ligneRepository.existsById(id);
    }
}