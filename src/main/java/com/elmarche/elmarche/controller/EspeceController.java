package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.service.EspeceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/especes")
@RequiredArgsConstructor
public class EspeceController {

    private final EspeceService especeService;
    /**
     * Create a new espece
     * POST /api/especes
     */
    @PostMapping
    public ResponseEntity<?> createEspece(@Valid @RequestBody Espece espece) {
        try {
            Espece createdEspece = especeService.createEspece(espece);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEspece);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Create an espece with parameters (more convenient)
     * POST /api/especes/create
     * Body: { "designation": "Thon", "famille": "Poissons", "imageUrl": "https://...", "uniteDefaut": "kg" }
     */
    @PostMapping("/create")
    public ResponseEntity<?> createEspeceWithParams(@RequestBody Map<String, String> request) {
        try {
            String designation = request.get("designation");
            String famille = request.get("famille");
            String imageUrl = request.get("imageUrl");
            String uniteDefaut = request.get("uniteDefaut");

            Espece espece = Espece.builder()
                    .designation(designation)
                    .famille(famille)
                    .imageUrl(imageUrl)
                    .uniteDefaut(uniteDefaut)
                    .build();

            Espece createdEspece = especeService.createEspece(espece);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEspece);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Get all especes
     * GET /api/especes
     */
    @GetMapping
    public ResponseEntity<?> getAllEspeces() {
        try {
            List<Espece> especes = especeService.getAllEspeces();
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée");
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get espece by ID
     * GET /api/especes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEspeceById(@PathVariable Long id) {
        try {
            Espece espece = especeService.getEspeceById(id)
                    .orElseThrow(() -> new RuntimeException("Espèce avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(espece);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Find espece by designation (exact match)
     * GET /api/especes/designation/{designation}
     */
    @GetMapping("/designation/{designation}")
    public ResponseEntity<?> getEspeceByDesignation(@PathVariable String designation) {
        try {
            Espece espece = especeService.getEspeceByDesignation(designation)
                    .orElseThrow(() -> new RuntimeException("Espèce avec la désignation '" + designation + "' n'existe pas"));
            return ResponseEntity.ok(espece);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Search especes by designation (partial match)
     * GET /api/especes/search/designation?q=...
     */
    @GetMapping("/search/designation")
    public ResponseEntity<?> searchEspecesByDesignation(@RequestParam String q) {
        try {
            List<Espece> especes = especeService.searchEspecesByDesignation(q);
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée avec la désignation contenant: " + q);
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get especes by famille (exact match)
     * GET /api/especes/famille/{famille}
     */
    @GetMapping("/famille/{famille}")
    public ResponseEntity<?> getEspecesByFamille(@PathVariable String famille) {
        try {
            List<Espece> especes = especeService.getEspecesByFamille(famille);
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée pour la famille: " + famille);
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Search especes by famille (partial match)
     * GET /api/especes/search/famille?q=...
     */
    @GetMapping("/search/famille")
    public ResponseEntity<?> searchEspecesByFamille(@RequestParam String q) {
        try {
            List<Espece> especes = especeService.searchEspecesByFamille(q);
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée avec la famille contenant: " + q);
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all especes ordered by designation
     * GET /api/especes/sorted/designation
     */
    @GetMapping("/sorted/designation")
    public ResponseEntity<?> getAllEspecesOrderedByDesignation() {
        try {
            List<Espece> especes = especeService.getAllEspecesOrderedByDesignation();
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée");
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get all especes ordered by famille
     * GET /api/especes/sorted/famille
     */
    @GetMapping("/sorted/famille")
    public ResponseEntity<?> getAllEspecesOrderedByFamille() {
        try {
            List<Espece> especes = especeService.getAllEspecesOrderedByFamille();
            if (especes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune espèce trouvée");
            }
            return ResponseEntity.ok(especes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Update an espece
     * PUT /api/especes/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEspece(
            @PathVariable Long id,
            @Valid @RequestBody Espece espece) {
        try {
            Espece updatedEspece = especeService.updateEspece(id, espece);
            return ResponseEntity.ok(updatedEspece);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }
    /**
     * Update espece designation
     * PATCH /api/especes/{id}/designation
     * Body: { "designation": "Thon rouge" }
     */
    @PatchMapping("/{id}/designation")
    public ResponseEntity<?> updateDesignation(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String designation = request.get("designation");
            if (designation == null || designation.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La désignation ne peut pas être vide");
            }
            Espece updatedEspece = especeService.updateDesignation(id, designation);
            return ResponseEntity.ok(updatedEspece);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Update espece famille
     * PATCH /api/especes/{id}/famille
     * Body: { "famille": "Poissons pélagiques" }
     */
    @PatchMapping("/{id}/famille")
    public ResponseEntity<?> updateFamille(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String famille = request.get("famille");
            Espece updatedEspece = especeService.updateFamille(id, famille);
            return ResponseEntity.ok(updatedEspece);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour la famille. " + e.getMessage());
        }
    }
    /**
     * Delete an espece
     * DELETE /api/especes/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEspece(@PathVariable Long id) {
        try {
            especeService.deleteEspece(id);
            return ResponseEntity.ok("Espèce supprimée avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Espèce avec l'ID " + id + " n'existe pas");
        }
    }
    /**
     * Check if designation exists
     * GET /api/especes/exists/designation/{designation}
     */
    @GetMapping("/exists/designation/{designation}")
    public ResponseEntity<?> designationExists(@PathVariable String designation) {
        try {
            boolean exists = especeService.designationExists(designation);
            return ResponseEntity.ok(exists);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count especes by famille
     * GET /api/especes/count/famille/{famille}
     */
    @GetMapping("/count/famille/{famille}")
    public ResponseEntity<?> countEspecesByFamille(@PathVariable String famille) {
        try {
            Long count = especeService.countEspecesByFamille(famille);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get total number of especes
     * GET /api/especes/count
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalEspeces() {
        try {
            long count = especeService.getTotalEspeces();
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}