package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.LigneCommande;
import com.elmarche.elmarche.service.LigneCommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lignes-commande")
@RequiredArgsConstructor
public class LigneCommandeController {

    private final LigneCommandeService ligneService;
    /**
     * Create a new ligne commande
     * POST /api/lignes-commande
     */
    @PostMapping
    public ResponseEntity<?> createLigneCommande(@Valid @RequestBody LigneCommande ligne) {
        try {
            LigneCommande createdLigne = ligneService.createLigneCommande(ligne);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLigne);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Create a ligne commande with IDs (more convenient)
     * POST /api/lignes-commande/create
     * Body: { "commandeId": 1, "produitId": 2, "quantity": 5 }
     */
    @PostMapping("/create")
    public ResponseEntity<?> createLigneCommandeWithIds(
            @RequestBody Map<String, Object> request) {
        try {
            Long commandeId = Long.valueOf(request.get("commandeId").toString());
            Long produitId = Long.valueOf(request.get("produitId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());

            LigneCommande createdLigne = ligneService.createLigneCommande(commandeId, produitId, quantity);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLigne);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Get all lignes commande
     * GET /api/lignes-commande
     */
    @GetMapping
    public ResponseEntity<?> getAllLignesCommande() {
        try {
            List<LigneCommande> lignes = ligneService.getAllLignesCommande();
            if (lignes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune ligne de commande trouvée");
            }
            return ResponseEntity.ok(lignes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get ligne commande by ID
     * GET /api/lignes-commande/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getLigneCommandeById(@PathVariable Long id) {
        try {
            LigneCommande ligne = ligneService.getLigneCommandeById(id)
                    .orElseThrow(() -> new RuntimeException("Ligne de commande avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(ligne);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all lignes for a specific commande
     * GET /api/lignes-commande/commande/{commandeId}
     */
    @GetMapping("/commande/{commandeId}")
    public ResponseEntity<?> getLignesByCommandeId(@PathVariable Long commandeId) {
        try {
            List<LigneCommande> lignes = ligneService.getLignesByCommandeId(commandeId);
            if (lignes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune ligne de commande trouvée pour la commande avec l'ID: " + commandeId);
            }
            return ResponseEntity.ok(lignes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all lignes for a specific product
     * GET /api/lignes-commande/produit/{produitId}
     */
    @GetMapping("/produit/{produitId}")
    public ResponseEntity<?> getLignesByProduitId(@PathVariable Long produitId) {
        try {
            List<LigneCommande> lignes = ligneService.getLignesByProduitId(produitId);
            if (lignes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune ligne de commande trouvée pour le produit avec l'ID: " + produitId);
            }
            return ResponseEntity.ok(lignes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Find ligne by commande and produit
     * GET /api/lignes-commande/find?commandeId=...&produitId=...
     */
    @GetMapping("/find")
    public ResponseEntity<?> findByCommandeAndProduit(
            @RequestParam Long commandeId,
            @RequestParam Long produitId) {
        try {
            LigneCommande ligne = ligneService.findByCommandeAndProduit(commandeId, produitId)
                    .orElseThrow(() -> new RuntimeException(
                            "Aucune ligne trouvée pour la commande " + commandeId + " et le produit " + produitId));
            return ResponseEntity.ok(ligne);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Update a ligne commande
     * PUT /api/lignes-commande/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLigneCommande(
            @PathVariable Long id,
            @Valid @RequestBody LigneCommande ligne) {
        try {
            LigneCommande updatedLigne = ligneService.updateLigneCommande(id, ligne);
            return ResponseEntity.ok(updatedLigne);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }
    /**
     * Update only the quantity
     * PATCH /api/lignes-commande/{id}/quantity
     * Body: { "quantity": 10 }
     */
    @PatchMapping("/{id}/quantity")
    public ResponseEntity<?> updateQuantity(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer quantity = request.get("quantity");
            if (quantity == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La quantité ne peut pas être vide");
            }
            LigneCommande updatedLigne = ligneService.updateQuantity(id, quantity);
            return ResponseEntity.ok(updatedLigne);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Delete a ligne commande
     * DELETE /api/lignes-commande/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLigneCommande(@PathVariable Long id) {
        try {
            ligneService.deleteLigneCommande(id);
            return ResponseEntity.ok("Ligne de commande supprimée avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Ligne de commande avec l'ID " + id + " n'existe pas");
        }
    }
    /**
     * Calculate total price for a commande
     * GET /api/lignes-commande/commande/{commandeId}/total
     */
    @GetMapping("/commande/{commandeId}/total")
    public ResponseEntity<?> calculateTotalForCommande(@PathVariable Long commandeId) {
        try {
            Double total = ligneService.calculateTotalForCommande(commandeId);
            return ResponseEntity.ok(total);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Calculate total quantity for a commande
     * GET /api/lignes-commande/commande/{commandeId}/total-quantity
     */
    @GetMapping("/commande/{commandeId}/total-quantity")
    public ResponseEntity<?> calculateTotalQuantityForCommande(@PathVariable Long commandeId) {
        try {
            Integer total = ligneService.calculateTotalQuantityForCommande(commandeId);
            return ResponseEntity.ok(total);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get total quantity sold for a product
     * GET /api/lignes-commande/produit/{produitId}/total-sold
     */
    @GetMapping("/produit/{produitId}/total-sold")
    public ResponseEntity<?> getTotalQuantitySoldForProduct(@PathVariable Long produitId) {
        try {
            Integer total = ligneService.getTotalQuantitySoldForProduct(produitId);
            return ResponseEntity.ok(total);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}