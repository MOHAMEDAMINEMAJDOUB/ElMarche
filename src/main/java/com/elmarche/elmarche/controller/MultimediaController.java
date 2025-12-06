package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Multimedia;
import com.elmarche.elmarche.service.MultimediaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/multimedia")
@RequiredArgsConstructor
public class MultimediaController {

    private final MultimediaService multimediaService;
    /**
     * Create a new multimedia
     * POST /api/multimedia
     */
    @PostMapping
    public ResponseEntity<?> createMultimedia(@Valid @RequestBody Multimedia multimedia) {
        try {
            Multimedia createdMultimedia = multimediaService.createMultimedia(multimedia);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMultimedia);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Create a multimedia with IDs (more convenient)
     * POST /api/multimedia/create
     * Body: { "produitId": 1, "typeMedia": "image", "url": "https://..." }
     */
    @PostMapping("/create")
    public ResponseEntity<?> createMultimediaWithIds(@RequestBody Map<String, Object> request) {
        try {
            Long produitId = Long.valueOf(request.get("produitId").toString());
            String typeMedia = request.get("typeMedia").toString();
            String url = request.get("url").toString();

            Multimedia createdMultimedia = multimediaService.createMultimedia(produitId, typeMedia, url);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMultimedia);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Get all multimedia
     * GET /api/multimedia
     */
    @GetMapping
    public ResponseEntity<?> getAllMultimedia() {
        try {
            List<Multimedia> multimediaList = multimediaService.getAllMultimedia();
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé");
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get multimedia by ID
     * GET /api/multimedia/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getMultimediaById(@PathVariable Long id) {
        try {
            Multimedia multimedia = multimediaService.getMultimediaById(id)
                    .orElseThrow(() -> new RuntimeException("Média avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(multimedia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all multimedia for a produit
     * GET /api/multimedia/produit/{produitId}
     */
    @GetMapping("/produit/{produitId}")
    public ResponseEntity<?> getMultimediaByProduitId(@PathVariable Long produitId) {
        try {
            List<Multimedia> multimediaList = multimediaService.getMultimediaByProduitId(produitId);
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé pour le produit avec l'ID: " + produitId);
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get multimedia by type
     * GET /api/multimedia/type/{typeMedia}
     */
    @GetMapping("/type/{typeMedia}")
    public ResponseEntity<?> getMultimediaByType(@PathVariable String typeMedia) {
        try {
            List<Multimedia> multimediaList = multimediaService.getMultimediaByType(typeMedia);
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé pour le type: " + typeMedia);
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get multimedia by produit and type
     * GET /api/multimedia/produit/{produitId}/type/{typeMedia}
     */
    @GetMapping("/produit/{produitId}/type/{typeMedia}")
    public ResponseEntity<?> getMultimediaByProduitAndType(
            @PathVariable Long produitId,
            @PathVariable String typeMedia) {
        try {
            List<Multimedia> multimediaList = multimediaService.getMultimediaByProduitAndType(produitId, typeMedia);
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé pour le produit " + produitId + " avec le type: " + typeMedia);
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get images for a produit
     * GET /api/multimedia/produit/{produitId}/images
     */
    @GetMapping("/produit/{produitId}/images")
    public ResponseEntity<?> getImagesByProduitId(@PathVariable Long produitId) {
        try {
            List<Multimedia> images = multimediaService.getImagesByProduitId(produitId);
            if (images.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune image trouvée pour le produit avec l'ID: " + produitId);
            }
            return ResponseEntity.ok(images);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get videos for a produit
     * GET /api/multimedia/produit/{produitId}/videos
     */
    @GetMapping("/produit/{produitId}/videos")
    public ResponseEntity<?> getVideosByProduitId(@PathVariable Long produitId) {
        try {
            List<Multimedia> videos = multimediaService.getVideosByProduitId(produitId);
            if (videos.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune vidéo trouvée pour le produit avec l'ID: " + produitId);
            }
            return ResponseEntity.ok(videos);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get multimedia by URL
     * GET /api/multimedia/url?url=...
     */
    @GetMapping("/url")
    public ResponseEntity<?> getMultimediaByUrl(@RequestParam String url) {
        try {
            List<Multimedia> multimediaList = multimediaService.getMultimediaByUrl(url);
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé avec l'URL: " + url);
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Search multimedia by URL containing substring
     * GET /api/multimedia/search?urlPart=...
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchMultimediaByUrl(@RequestParam String urlPart) {
        try {
            List<Multimedia> multimediaList = multimediaService.searchMultimediaByUrl(urlPart);
            if (multimediaList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun média trouvé contenant: " + urlPart);
            }
            return ResponseEntity.ok(multimediaList);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Update a multimedia
     * PUT /api/multimedia/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMultimedia(
            @PathVariable Long id,
            @Valid @RequestBody Multimedia multimedia) {
        try {
            Multimedia updatedMultimedia = multimediaService.updateMultimedia(id, multimedia);
            return ResponseEntity.ok(updatedMultimedia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }
    /**
     * Update multimedia URL
     * PATCH /api/multimedia/{id}/url
     * Body: { "url": "https://..." }
     */
    @PatchMapping("/{id}/url")
    public ResponseEntity<?> updateUrl(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String url = request.get("url");
            if (url == null || url.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("L'URL ne peut pas être vide");
            }
            Multimedia updatedMultimedia = multimediaService.updateUrl(id, url);
            return ResponseEntity.ok(updatedMultimedia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Update multimedia type
     * PATCH /api/multimedia/{id}/type
     * Body: { "type": "video" }
     */
    @PatchMapping("/{id}/type")
    public ResponseEntity<?> updateType(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String type = request.get("type");
            if (type == null || type.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Le type ne peut pas être vide");
            }
            Multimedia updatedMultimedia = multimediaService.updateType(id, type);
            return ResponseEntity.ok(updatedMultimedia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    /**
     * Delete a multimedia
     * DELETE /api/multimedia/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMultimedia(@PathVariable Long id) {
        try {
            multimediaService.deleteMultimedia(id);
            return ResponseEntity.ok("Média supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Média avec l'ID " + id + " n'existe pas");
        }
    }
    /**
     * Delete all multimedia for a produit
     * DELETE /api/multimedia/produit/{produitId}
     */
    @DeleteMapping("/produit/{produitId}")
    public ResponseEntity<?> deleteAllMultimediaForProduit(@PathVariable Long produitId) {
        try {
            multimediaService.deleteAllMultimediaForProduit(produitId);
            return ResponseEntity.ok("Tous les médias du produit " + produitId + " ont été supprimés");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Delete all multimedia of a specific type for a produit
     * DELETE /api/multimedia/produit/{produitId}/type/{typeMedia}
     */
    @DeleteMapping("/produit/{produitId}/type/{typeMedia}")
    public ResponseEntity<?> deleteMultimediaByProduitAndType(
            @PathVariable Long produitId,
            @PathVariable String typeMedia) {
        try {
            multimediaService.deleteMultimediaByProduitAndType(produitId, typeMedia);
            return ResponseEntity.ok("Tous les médias de type " + typeMedia + " du produit " + produitId + " ont été supprimés");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Check if produit has multimedia
     * GET /api/multimedia/produit/{produitId}/has-media
     */
    @GetMapping("/produit/{produitId}/has-media")
    public ResponseEntity<?> produitHasMultimedia(@PathVariable Long produitId) {
        try {
            boolean hasMedia = multimediaService.produitHasMultimedia(produitId);
            return ResponseEntity.ok(hasMedia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Check if produit has multimedia of specific type
     * GET /api/multimedia/produit/{produitId}/has-type/{typeMedia}
     */
    @GetMapping("/produit/{produitId}/has-type/{typeMedia}")
    public ResponseEntity<?> produitHasMultimediaOfType(
            @PathVariable Long produitId,
            @PathVariable String typeMedia) {
        try {
            boolean hasType = multimediaService.produitHasMultimediaOfType(produitId, typeMedia);
            return ResponseEntity.ok(hasType);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count multimedia by produit
     * GET /api/multimedia/count/produit/{produitId}
     */
    @GetMapping("/count/produit/{produitId}")
    public ResponseEntity<?> countMultimediaByProduit(@PathVariable Long produitId) {
        try {
            Long count = multimediaService.countMultimediaByProduit(produitId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count multimedia by type
     * GET /api/multimedia/count/type/{typeMedia}
     */
    @GetMapping("/count/type/{typeMedia}")
    public ResponseEntity<?> countMultimediaByType(@PathVariable String typeMedia) {
        try {
            Long count = multimediaService.countMultimediaByType(typeMedia);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get total number of multimedia
     * GET /api/multimedia/count
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalMultimedia() {
        try {
            long count = multimediaService.getTotalMultimedia();
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}