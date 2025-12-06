package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.service.ProduitService;
import com.elmarche.elmarche.dto.ProduitWithImagesDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
public class ProduitController {

    private final ProduitService produitService;

    /**
     * Create a new produit
     * POST /api/produits
     */
    @PostMapping
    public ResponseEntity<?> createProduit(@Valid @RequestBody Produit produit) {
        try {
            Produit createdProduit = produitService.createProduit(produit);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduit);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    /**
     * Create a produit with IDs (more convenient)
     * POST /api/produits/create
     * Body: { "agentId": 1, "type": "poisson", "prix": 25.5, "unite": "kg", "etat": "frais" }
     * Note: unite is used for component creation, not stored in produit table
     */
    @PostMapping("/create")
    public ResponseEntity<?> createProduitWithIds(@RequestBody Map<String, Object> request) {
        try {
            Long agentId = Long.valueOf(request.get("agentId").toString());
            String type = request.get("type").toString();
            Double prix = Double.valueOf(request.get("prix").toString());
            String unite = request.get("unite") != null ? request.get("unite").toString() : "kg";
            String etat = request.get("etat") != null ? request.get("etat").toString() : null;

            Produit createdProduit = produitService.createProduit(agentId, type, prix, unite, etat);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduit);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    /**
     * Get all produits
     * GET /api/produits
     */
    @GetMapping
    public ResponseEntity<List<Produit>> getAllProduits() {
        try {
            List<Produit> produits = produitService.getAllProduits();
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }
    }

    /**
     * Get produit by ID
     * GET /api/produits/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduitById(@PathVariable Long id) {
        try {
            Produit produit = produitService.getProduitById(id)
                    .orElseThrow(() -> new RuntimeException("Produit avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(produit);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get all produits by agent ID
     * GET /api/produits/agent/{agentId}
     */
    @GetMapping("/agent/{agentId}")
    public ResponseEntity<?> getProduitsByAgentId(@PathVariable Long agentId) {
        try {
            List<Produit> produits = produitService.getProduitsByAgentId(agentId);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour l'agent avec l'ID: " + agentId);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by type
     * GET /api/produits/type/{type}
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<?> getProduitsByType(@PathVariable String type) {
        try {
            List<Produit> produits = produitService.getProduitsByType(type);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour le type: " + type);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by etat
     * GET /api/produits/etat/{etat}
     */
    @GetMapping("/etat/{etat}")
    public ResponseEntity<?> getProduitsByEtat(@PathVariable String etat) {
        try {
            List<Produit> produits = produitService.getProduitsByEtat(etat);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour l'état: " + etat);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by type and etat
     * GET /api/produits/filter?type=...&etat=...
     */
    @GetMapping("/filter")
    public ResponseEntity<?> getProduitsByTypeAndEtat(
            @RequestParam String type,
            @RequestParam String etat) {
        try {
            List<Produit> produits = produitService.getProduitsByTypeAndEtat(type, etat);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour le type: " + type + " et l'état: " + etat);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by price range
     * GET /api/produits/price-range?min=10&max=50
     */
    @GetMapping("/price-range")
    public ResponseEntity<?> getProduitsByPriceRange(
            @RequestParam Double min,
            @RequestParam Double max) {
        try {
            List<Produit> produits = produitService.getProduitsByPriceRange(min, max);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé dans la gamme de prix: " + min + " - " + max);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by date production range
     * GET /api/produits/date-range?start=2025-01-01&end=2025-12-31
     */
    @GetMapping("/date-range")
    public ResponseEntity<?> getProduitsByDateProductionRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        try {
            List<Produit> produits = produitService.getProduitsByDateProductionRange(start, end);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé dans la période spécifiée");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by agent and type
     * GET /api/produits/agent/{agentId}/type/{type}
     */
    @GetMapping("/agent/{agentId}/type/{type}")
    public ResponseEntity<?> getProduitsByAgentAndType(
            @PathVariable Long agentId,
            @PathVariable String type) {
        try {
            List<Produit> produits = produitService.getProduitsByAgentAndType(agentId, type);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour l'agent " + agentId + " avec le type: " + type);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get produits by agent and etat
     * GET /api/produits/agent/{agentId}/etat/{etat}
     */
    @GetMapping("/agent/{agentId}/etat/{etat}")
    public ResponseEntity<?> getProduitsByAgentAndEtat(
            @PathVariable Long agentId,
            @PathVariable String etat) {
        try {
            List<Produit> produits = produitService.getProduitsByAgentAndEtat(agentId, etat);
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé pour l'agent " + agentId + " avec l'état: " + etat);
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get fresh products
     * GET /api/produits/fresh
     */
    @GetMapping("/fresh")
    public ResponseEntity<?> getFreshProducts() {
        try {
            List<Produit> produits = produitService.getFreshProducts();
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit frais trouvé");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get available products (price > 0)
     * GET /api/produits/available
     */
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableProducts() {
        try {
            List<Produit> produits = produitService.getAvailableProducts();
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit disponible trouvé");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get all produits ordered by price (ascending)
     * GET /api/produits/sorted/price-asc
     */
    @GetMapping("/sorted/price-asc")
    public ResponseEntity<?> getAllProduitsByPriceAsc() {
        try {
            List<Produit> produits = produitService.getAllProduitsByPriceAsc();
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Get all produits ordered by price (descending)
     * GET /api/produits/sorted/price-desc
     */
    @GetMapping("/sorted/price-desc")
    public ResponseEntity<?> getAllProduitsByPriceDesc() {
        try {
            List<Produit> produits = produitService.getAllProduitsByPriceDesc();
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Get all produits ordered by date (most recent first)
     * GET /api/produits/sorted/recent
     */
    @GetMapping("/sorted/recent")
    public ResponseEntity<?> getAllProduitsByDateDesc() {
        try {
            List<Produit> produits = produitService.getAllProduitsByDateDesc();
            if (produits.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun produit trouvé");
            }
            return ResponseEntity.ok(produits);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Update a produit
     * PUT /api/produits/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduit(
            @PathVariable Long id,
            @Valid @RequestBody Produit produit) {
        try {
            Produit updatedProduit = produitService.updateProduit(id, produit);
            return ResponseEntity.ok(updatedProduit);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }

    /**
     * Update produit price
     * PATCH /api/produits/{id}/price
     * Body: { "price": 29.99 }
     */
    @PatchMapping("/{id}/price")
    public ResponseEntity<?> updatePrice(
            @PathVariable Long id,
            @RequestBody Map<String, Double> request) {
        try {
            Double price = request.get("price");
            if (price == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Le prix ne peut pas être vide");
            }
            Produit updatedProduit = produitService.updatePrice(id, price);
            return ResponseEntity.ok(updatedProduit);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Update produit etat
     * PATCH /api/produits/{id}/etat
     * Body: { "etat": "surgelé" }
     */
    @PatchMapping("/{id}/etat")
    public ResponseEntity<?> updateEtat(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String etat = request.get("etat");
            if (etat == null || etat.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("L'état ne peut pas être vide");
            }
            Produit updatedProduit = produitService.updateEtat(id, etat);
            return ResponseEntity.ok(updatedProduit);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Update produit stock quantity
     * PATCH /api/produits/{id}/stock
     * Body: { "stockQuantity": 55 }
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<?> updateStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer stockQuantity = request.get("stockQuantity");
            if (stockQuantity == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La quantité de stock ne peut pas être vide");
            }
            if (stockQuantity < 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La quantité de stock ne peut pas être négative");
            }
            Produit updatedProduit = produitService.updateStock(id, stockQuantity);
            return ResponseEntity.ok(updatedProduit);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Delete a produit
     * DELETE /api/produits/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduit(@PathVariable Long id) {
        try {
            produitService.deleteProduit(id);
            return ResponseEntity.ok("Produit supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Produit avec l'ID " + id + " n'existe pas");
        }
    }

    /**
     * Count produits by agent
     * GET /api/produits/count/agent/{agentId}
     */
    @GetMapping("/count/agent/{agentId}")
    public ResponseEntity<?> countProduitsByAgent(@PathVariable Long agentId) {
        try {
            Long count = produitService.countProduitsByAgent(agentId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Count produits by type
     * GET /api/produits/count/type/{type}
     */
    @GetMapping("/count/type/{type}")
    public ResponseEntity<?> countProduitsByType(@PathVariable String type) {
        try {
            Long count = produitService.countProduitsByType(type);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Count produits by etat
     * GET /api/produits/count/etat/{etat}
     */
    @GetMapping("/count/etat/{etat}")
    public ResponseEntity<?> countProduitsByEtat(@PathVariable String etat) {
        try {
            Long count = produitService.countProduitsByEtat(etat);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Get total number of produits
     * GET /api/produits/count
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalProduits() {
        try {
            long count = produitService.getTotalProduits();
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    /**
     * Get all produits with multimedia (images)
     * GET /api/produits/with-images
     */
    @GetMapping("/with-images")
    public ResponseEntity<?> getProduitsWithImages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        try {
            if (page >= 0 && size > 0) {
                // Return paginated results
                var paginatedResult = produitService.getProduitsWithImagesPaginated(page, size);
                return ResponseEntity.ok(paginatedResult);
            } else {
                // Return all results (backward compatibility)
                List<ProduitWithImagesDTO> produits = produitService.getProduitsWithImages();
                return ResponseEntity.ok(produits);
            }
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    /**
     * Get available produits only (quantity > 0) with multimedia (images)
     * GET /api/produits/available-with-stock
     */
    @GetMapping("/available-with-stock")
    public ResponseEntity<?> getAvailableProduitsWithStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {
        try {
            if (page == 0 && size == 1000) {
                // Return all results without pagination
                List<ProduitWithImagesDTO> produits = produitService.getAllAvailableProduitsWithImages();
                return ResponseEntity.ok(produits);
            } else {
                // Return paginated results
                var paginatedResult = produitService.getAvailableProduitsWithImages(page, size);
                return ResponseEntity.ok(paginatedResult);
            }
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    /**
     * Create a pack with multiple species and quantities
     * POST /api/produits/packs/create
     * Body: { 
     *   "type": "Pack Mer", 
     *   "prix": 45.0, 
     *   "description": "Pack avec dorade et thon",
     *   "stockQuantity": 10,
     *   "components": [
     *     {"especeId": 1, "quantity": 2, "unite": "pièce"},
     *     {"especeId": 2, "quantity": 1, "unite": "kg"}
     *   ],
     *   "agentId": 1 
     * }
     */
    @PostMapping("/packs/create")
    public ResponseEntity<?> createPack(@RequestBody Map<String, Object> request) {
        try {
            String type = request.get("type").toString();
            Double prix = Double.valueOf(request.get("prix").toString());
            String description = request.get("description") != null ? request.get("description").toString() : "";
            Integer stockQuantity = Integer.valueOf(request.get("stockQuantity").toString());
            Long agentId = request.get("agentId") != null ? Long.valueOf(request.get("agentId").toString()) : null;
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> components = (List<Map<String, Object>>) request.get("components");
            
            if (components == null || components.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Un pack doit contenir au moins un composant");
            }
            
            Produit createdPack = produitService.createPack(type, prix, description, stockQuantity, components, agentId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPack);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

}