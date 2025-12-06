package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Component;
import com.elmarche.elmarche.service.ComponentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/components")
@RequiredArgsConstructor
public class ComponentController {

    private final ComponentService componentService;
    /**
     * Create a new component
     * POST /api/components
     */
    @PostMapping
    public ResponseEntity<?> createComponent(@Valid @RequestBody Component component) {
        try {
            Component createdComponent = componentService.createComponent(component);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdComponent);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Create a component with IDs (more convenient)
     * POST /api/components/create
     * Body: { "produitId": 1, "especeId": 2, "unite": "kg", "qte": 5.5 }
     */
    @PostMapping("/create")
    public ResponseEntity<?> createComponentWithIds(@RequestBody Map<String, Object> request) {
        try {
            Long produitId = Long.valueOf(request.get("produitId").toString());
            Long especeId = Long.valueOf(request.get("especeId").toString());
            String unite = request.get("unite").toString();
            Double qte = Double.valueOf(request.get("qte").toString());

            Component createdComponent = componentService.createComponent(produitId, especeId, unite, qte);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdComponent);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Get all components
     * GET /api/components
     */
    @GetMapping
    public ResponseEntity<List<Component>> getAllComponents() {
        try {
            List<Component> components = componentService.getAllComponents();
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    /**
     * Get component by ID
     * GET /api/components/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getComponentById(@PathVariable Long id) {
        try {
            Component component = componentService.getComponentById(id)
                    .orElseThrow(() -> new RuntimeException("Composant avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(component);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all components for a produit
     * GET /api/components/produit/{produitId}
     */
    @GetMapping("/produit/{produitId}")
    public ResponseEntity<?> getComponentsByProduitId(@PathVariable Long produitId) {
        try {
            List<Component> components = componentService.getComponentsByProduitId(produitId);
            if (components.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun composant trouvé pour le produit avec l'ID: " + produitId);
            }
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all components for an espece
     * GET /api/components/espece/{especeId}
     */
    @GetMapping("/espece/{especeId}")
    public ResponseEntity<?> getComponentsByEspeceId(@PathVariable Long especeId) {
        try {
            List<Component> components = componentService.getComponentsByEspeceId(especeId);
            if (components.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun composant trouvé pour l'espèce avec l'ID: " + especeId);
            }
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Find specific component by produit and espece
     * GET /api/components/find?produitId=...&especeId=...
     */
    @GetMapping("/find")
    public ResponseEntity<?> findByProduitAndEspece(
            @RequestParam Long produitId,
            @RequestParam Long especeId) {
        try {
            Component component = componentService.findByProduitAndEspece(produitId, especeId)
                    .orElseThrow(() -> new RuntimeException(
                            "Aucun composant trouvé pour le produit " + produitId + " et l'espèce " + especeId));
            return ResponseEntity.ok(component);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get components by unite
     * GET /api/components/unite/{unite}
     */
    @GetMapping("/unite/{unite}")
    public ResponseEntity<?> getComponentsByUnite(@PathVariable String unite) {
        try {
            List<Component> components = componentService.getComponentsByUnite(unite);
            if (components.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun composant trouvé avec l'unité: " + unite);
            }
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get components by produit and unite
     * GET /api/components/produit/{produitId}/unite/{unite}
     */
    @GetMapping("/produit/{produitId}/unite/{unite}")
    public ResponseEntity<?> getComponentsByProduitAndUnite(
            @PathVariable Long produitId,
            @PathVariable String unite) {
        try {
            List<Component> components = componentService.getComponentsByProduitAndUnite(produitId, unite);
            if (components.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun composant trouvé pour le produit " + produitId + " avec l'unité: " + unite);
            }
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Calculate total quantity for a produit (sum of all components)
     * GET /api/components/produit/{produitId}/total-quantity
     */
    @GetMapping("/produit/{produitId}/total-quantity")
    public ResponseEntity<?> calculateTotalQuantityForProduit(@PathVariable Long produitId) {
        try {
            Double total = componentService.calculateTotalQuantityForProduit(produitId);
            return ResponseEntity.ok(total);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Calculate quantity for a specific espece in a produit
     * GET /api/components/produit/{produitId}/espece/{especeId}/quantity
     */
    @GetMapping("/produit/{produitId}/espece/{especeId}/quantity")
    public ResponseEntity<?> calculateQuantityForEspeceInProduit(
            @PathVariable Long produitId,
            @PathVariable Long especeId) {
        try {
            Double quantity = componentService.calculateQuantityForEspeceInProduit(produitId, especeId);
            return ResponseEntity.ok(quantity);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get components with stock available (quantity > 0)
     * GET /api/components/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<Component>> getComponentsWithStock() {
        try {
            List<Component> components = componentService.getComponentsWithStock();
            return ResponseEntity.ok(components);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }
    }

    /**
     * Update a component
     * PUT /api/components/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateComponent(
            @PathVariable Long id,
            @Valid @RequestBody Component component) {
        try {
            Component updatedComponent = componentService.updateComponent(id, component);
            return ResponseEntity.ok(updatedComponent);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }
    /**
     * Update component quantity
     * PATCH /api/components/{id}/quantity
     * Body: { "qte": 10.5 }
     */
    @PatchMapping("/{id}/quantity")
    public ResponseEntity<?> updateQuantity(
            @PathVariable Long id,
            @RequestBody Map<String, Double> request) {
        try {
            Double qte = request.get("qte");
            if (qte == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La quantité ne peut pas être vide");
            }
            Component updatedComponent = componentService.updateQuantity(id, qte);
            return ResponseEntity.ok(updatedComponent);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Update component unite
     * PATCH /api/components/{id}/unite
     * Body: { "unite": "pièce" }
     */
    @PatchMapping("/{id}/unite")
    public ResponseEntity<?> updateUnite(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String unite = request.get("unite");
            if (unite == null || unite.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("L'unité ne peut pas être vide");
            }
            Component updatedComponent = componentService.updateUnite(id, unite);
            return ResponseEntity.ok(updatedComponent);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Delete a component
     * DELETE /api/components/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComponent(@PathVariable Long id) {
        try {
            componentService.deleteComponent(id);
            return ResponseEntity.ok("Composant supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Composant avec l'ID " + id + " n'existe pas");
        }
    }
    /**
     * Delete all components for a produit
     * DELETE /api/components/produit/{produitId}
     */
    @DeleteMapping("/produit/{produitId}")
    public ResponseEntity<?> deleteAllComponentsForProduit(@PathVariable Long produitId) {
        try {
            componentService.deleteAllComponentsForProduit(produitId);
            return ResponseEntity.ok("Tous les composants du produit " + produitId + " ont été supprimés");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Delete all components for an espece
     * DELETE /api/components/espece/{especeId}
     */
    @DeleteMapping("/espece/{especeId}")
    public ResponseEntity<?> deleteAllComponentsForEspece(@PathVariable Long especeId) {
        try {
            componentService.deleteAllComponentsForEspece(especeId);
            return ResponseEntity.ok("Tous les composants de l'espèce " + especeId + " ont été supprimés");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Check if produit has components
     * GET /api/components/produit/{produitId}/has-components
     */
    @GetMapping("/produit/{produitId}/has-components")
    public ResponseEntity<?> produitHasComponents(@PathVariable Long produitId) {
        try {
            boolean hasComponents = componentService.produitHasComponents(produitId);
            return ResponseEntity.ok(hasComponents);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Check if espece is used in any component
     * GET /api/components/espece/{especeId}/is-used
     */
    @GetMapping("/espece/{especeId}/is-used")
    public ResponseEntity<?> especeIsUsed(@PathVariable Long especeId) {
        try {
            boolean isUsed = componentService.especeIsUsed(especeId);
            return ResponseEntity.ok(isUsed);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count components by produit
     * GET /api/components/count/produit/{produitId}
     */
    @GetMapping("/count/produit/{produitId}")
    public ResponseEntity<?> countComponentsByProduit(@PathVariable Long produitId) {
        try {
            Long count = componentService.countComponentsByProduit(produitId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count components by espece
     * GET /api/components/count/espece/{especeId}
     */
    @GetMapping("/count/espece/{especeId}")
    public ResponseEntity<?> countComponentsByEspece(@PathVariable Long especeId) {
        try {
            Long count = componentService.countComponentsByEspece(especeId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get total number of components
     * GET /api/components/count
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalComponents() {
        try {
            long count = componentService.getTotalComponents();
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}