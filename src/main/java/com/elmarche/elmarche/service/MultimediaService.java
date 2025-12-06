package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Multimedia;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.repository.MultimediaRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MultimediaService {

    private final MultimediaRepository multimediaRepository;
    private final ProduitRepository produitRepository;

    /**
     * Create a new multimedia
     */
    public Multimedia createMultimedia(Multimedia multimedia) {
        // Validate produit exists
        if (multimedia.getProduit() == null || multimedia.getProduit().getNumPd() == null) {
            throw new IllegalArgumentException("Le produit est obligatoire");
        }

        Produit produit = produitRepository.findById(multimedia.getProduit().getNumPd())
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));

        multimedia.setProduit(produit);

        // Validate typeMedia
        if (multimedia.getTypeMedia() == null || multimedia.getTypeMedia().trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de média est obligatoire");
        }

        // Validate URL
        if (multimedia.getUrl() == null || multimedia.getUrl().trim().isEmpty()) {
            throw new IllegalArgumentException("L'URL est obligatoire");
        }

        return multimediaRepository.save(multimedia);
    }

    /**
     * Create a multimedia with IDs (more convenient)
     */
    public Multimedia createMultimedia(Long produitId, String typeMedia, String url) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));

        if (typeMedia == null || typeMedia.trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de média est obligatoire");
        }

        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("L'URL est obligatoire");
        }

        Multimedia multimedia = Multimedia.builder()
                .produit(produit)
                .typeMedia(typeMedia)
                .url(url)
                .build();

        return multimediaRepository.save(multimedia);
    }

    /**
     * Get all multimedia
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getAllMultimedia() {
        return multimediaRepository.findAll();
    }

    /**
     * Get multimedia by ID
     */
    @Transactional(readOnly = true)
    public Optional<Multimedia> getMultimediaById(Long id) {
        return multimediaRepository.findById(id);
    }

    /**
     * Get multimedia by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Multimedia getMultimediaByIdOrThrow(Long id) {
        return multimediaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Multimedia non trouvé avec l'ID: " + id));
    }

    /**
     * Get all multimedia for a produit
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getMultimediaByProduitId(Long produitId) {
        return multimediaRepository.findByProduitNumPd(produitId);
    }

    /**
     * Get multimedia by type
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getMultimediaByType(String typeMedia) {
        return multimediaRepository.findByTypeMediaIgnoreCase(typeMedia);
    }

    /**
     * Get multimedia by produit and type
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getMultimediaByProduitAndType(Long produitId, String typeMedia) {
        return multimediaRepository.findByProduitNumPdAndTypeMedia(produitId, typeMedia);
    }

    /**
     * Get images for a produit
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getImagesByProduitId(Long produitId) {
        return multimediaRepository.findByProduitNumPdAndTypeMedia(produitId, "image");
    }

    /**
     * Get videos for a produit
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getVideosByProduitId(Long produitId) {
        return multimediaRepository.findByProduitNumPdAndTypeMedia(produitId, "video");
    }

    /**
     * Get multimedia by URL
     */
    @Transactional(readOnly = true)
    public List<Multimedia> getMultimediaByUrl(String url) {
        return multimediaRepository.findByUrl(url);
    }

    /**
     * Search multimedia by URL containing substring
     */
    @Transactional(readOnly = true)
    public List<Multimedia> searchMultimediaByUrl(String urlPart) {
        return multimediaRepository.findByUrlContaining(urlPart);
    }

    /**
     * Update a multimedia
     */
    public Multimedia updateMultimedia(Long id, Multimedia updatedMultimedia) {
        Multimedia existingMultimedia = getMultimediaByIdOrThrow(id);

        // Update produit if provided
        if (updatedMultimedia.getProduit() != null && updatedMultimedia.getProduit().getNumPd() != null) {
            Produit produit = produitRepository.findById(updatedMultimedia.getProduit().getNumPd())
                    .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));
            existingMultimedia.setProduit(produit);
        }

        // Update typeMedia
        if (updatedMultimedia.getTypeMedia() != null && !updatedMultimedia.getTypeMedia().trim().isEmpty()) {
            existingMultimedia.setTypeMedia(updatedMultimedia.getTypeMedia());
        }

        // Update URL
        if (updatedMultimedia.getUrl() != null && !updatedMultimedia.getUrl().trim().isEmpty()) {
            existingMultimedia.setUrl(updatedMultimedia.getUrl());
        }

        return multimediaRepository.save(existingMultimedia);
    }

    /**
     * Update multimedia URL
     */
    public Multimedia updateUrl(Long id, String newUrl) {
        if (newUrl == null || newUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("L'URL ne peut pas être vide");
        }

        Multimedia multimedia = getMultimediaByIdOrThrow(id);
        multimedia.setUrl(newUrl);
        return multimediaRepository.save(multimedia);
    }

    /**
     * Update multimedia type
     */
    public Multimedia updateType(Long id, String newType) {
        if (newType == null || newType.trim().isEmpty()) {
            throw new IllegalArgumentException("Le type ne peut pas être vide");
        }

        Multimedia multimedia = getMultimediaByIdOrThrow(id);
        multimedia.setTypeMedia(newType);
        return multimediaRepository.save(multimedia);
    }

    /**
     * Delete a multimedia by ID
     */
    public void deleteMultimedia(Long id) {
        if (!multimediaRepository.existsById(id)) {
            throw new IllegalArgumentException("Multimedia non trouvé avec l'ID: " + id);
        }
        multimediaRepository.deleteById(id);
    }

    /**
     * Delete all multimedia for a produit
     */
    public void deleteAllMultimediaForProduit(Long produitId) {
        List<Multimedia> multimediaList = multimediaRepository.findByProduitNumPd(produitId);
        multimediaRepository.deleteAll(multimediaList);
    }

    /**
     * Delete all multimedia of a specific type for a produit
     */
    public void deleteMultimediaByProduitAndType(Long produitId, String typeMedia) {
        List<Multimedia> multimediaList = multimediaRepository.findByProduitNumPdAndTypeMedia(produitId, typeMedia);
        multimediaRepository.deleteAll(multimediaList);
    }

    /**
     * Check if multimedia exists by ID
     */
    @Transactional(readOnly = true)
    public boolean multimediaExists(Long id) {
        return multimediaRepository.existsById(id);
    }

    /**
     * Check if produit has multimedia
     */
    @Transactional(readOnly = true)
    public boolean produitHasMultimedia(Long produitId) {
        return multimediaRepository.existsByProduitNumPd(produitId);
    }

    /**
     * Check if produit has multimedia of specific type
     */
    @Transactional(readOnly = true)
    public boolean produitHasMultimediaOfType(Long produitId, String typeMedia) {
        return multimediaRepository.existsByProduitNumPdAndTypeMedia(produitId, typeMedia);
    }

    /**
     * Count multimedia by produit
     */
    @Transactional(readOnly = true)
    public Long countMultimediaByProduit(Long produitId) {
        return multimediaRepository.countByProduitNumPd(produitId);
    }

    /**
     * Count multimedia by type
     */
    @Transactional(readOnly = true)
    public Long countMultimediaByType(String typeMedia) {
        return multimediaRepository.countByTypeMedia(typeMedia);
    }

    /**
     * Get total number of multimedia
     */
    @Transactional(readOnly = true)
    public long getTotalMultimedia() {
        return multimediaRepository.count();
    }
}