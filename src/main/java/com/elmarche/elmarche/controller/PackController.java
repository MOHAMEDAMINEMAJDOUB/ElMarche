package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.dto.PackDTO;
import com.elmarche.elmarche.model.Component;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packs")
public class PackController {

    @Autowired
    private ProduitService produitService;

    /**
     * Create a new pack with multiple especies
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPack(
            @RequestParam String type,
            @RequestParam Double prix,
            @RequestParam(required = false) String description,
            @RequestParam Long agentId,
            @RequestParam Integer stockQuantity,
            @RequestBody List<Long> especeIds) {
        try {
            Produit pack = produitService.createPack(type, prix, description, agentId, stockQuantity, especeIds);
            return ResponseEntity.ok(pack);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating pack: " + e.getMessage());
        }
    }

    /**
     * Create a new pack with JSON payload (easier for frontend)
     */
    @PostMapping("/create-json")
    public ResponseEntity<?> createPackJson(@RequestBody PackCreateRequest request) {
        try {
            Produit pack = produitService.createPack(
                request.getType(), 
                request.getPrix(), 
                request.getDescription(), 
                request.getAgentId(), 
                request.getStockQuantity(), 
                request.getEspeceIds()
            );
            return ResponseEntity.ok(pack);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating pack: " + e.getMessage());
        }
    }

    // DTO for JSON pack creation
    public static class PackCreateRequest {
        private String type;
        private Double prix;
        private String description;
        private Long agentId;
        private Integer stockQuantity;
        private List<Long> especeIds;

        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public Double getPrix() { return prix; }
        public void setPrix(Double prix) { this.prix = prix; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public Long getAgentId() { return agentId; }
        public void setAgentId(Long agentId) { this.agentId = agentId; }
        
        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
        
        public List<Long> getEspeceIds() { return especeIds; }
        public void setEspeceIds(List<Long> especeIds) { this.especeIds = especeIds; }
    }

    /**
     * Update especies in an existing pack
     */
    @PutMapping("/{packId}/especies")
    public ResponseEntity<?> updatePackEspecies(
            @PathVariable Long packId,
            @RequestBody List<Long> especeIds) {
        try {
            Produit updatedPack = produitService.updatePackEspecies(packId, especeIds);
            return ResponseEntity.ok(updatedPack);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating pack especies: " + e.getMessage());
        }
    }

    /**
     * Get all especies in a pack with display order
     */
    @GetMapping("/{packId}/especies")
    public ResponseEntity<List<Component>> getPackEspecies(@PathVariable Long packId) {
        try {
            List<Component> components = produitService.getPackEspecies(packId);
            return ResponseEntity.ok(components);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get all pack products
     */
    @GetMapping("/all")
    public ResponseEntity<List<Produit>> getAllPacks() {
        List<Produit> packs = produitService.getAllPacks();
        return ResponseEntity.ok(packs);
    }

    /**
     * Get all single-species products
     */
    @GetMapping("/single-species")
    public ResponseEntity<List<Produit>> getSingleSpeciesProducts() {
        List<Produit> products = produitService.getSingleSpeciesProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Check if a product is available (has stock)
     */
    @GetMapping("/{productId}/availability")
    public ResponseEntity<Boolean> checkProductAvailability(@PathVariable Long productId) {
        try {
            boolean isAvailable = produitService.isProductAvailable(productId);
            return ResponseEntity.ok(isAvailable);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update stock quantity
     */
    @PutMapping("/{productId}/stock")
    public ResponseEntity<?> updateStock(
            @PathVariable Long productId,
            @RequestParam Integer stockQuantity) {
        try {
            Produit updatedProduct = produitService.updateStock(productId, stockQuantity);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating stock: " + e.getMessage());
        }
    }

    /**
     * Get available products (stock > 0)
     */
    @GetMapping("/available")
    public ResponseEntity<List<Produit>> getAvailableProducts() {
        List<Produit> availableProducts = produitService.getAvailableProducts();
        return ResponseEntity.ok(availableProducts);
    }

    /**
     * Get pack details with all especies
     */
    @GetMapping("/{packId}/details")
    public ResponseEntity<?> getPackDetails(@PathVariable Long packId) {
        try {
            PackDTO packDetails = produitService.getPackDetails(packId);
            return ResponseEntity.ok(packDetails);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error getting pack details: " + e.getMessage());
        }
    }

    /**
     * Get all available packs with full details
     */
    @GetMapping("/available-with-details")
    public ResponseEntity<List<PackDTO>> getAvailablePacksWithDetails() {
        List<PackDTO> availablePacks = produitService.getAvailablePacksWithDetails();
        return ResponseEntity.ok(availablePacks);
    }

    /**
     * Find packs containing a specific espece
     */
    @GetMapping("/containing-espece/{especeId}")
    public ResponseEntity<List<Produit>> findPacksContainingEspece(@PathVariable Long especeId) {
        List<Produit> packs = produitService.findPacksContainingEspece(especeId);
        return ResponseEntity.ok(packs);
    }
}