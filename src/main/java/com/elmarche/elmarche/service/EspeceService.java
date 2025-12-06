package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.model.Multimedia;
import com.elmarche.elmarche.repository.EspeceRepository;
import com.elmarche.elmarche.repository.MultimediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EspeceService {

    private final EspeceRepository especeRepository;
    private final MultimediaRepository multimediaRepository;

    /**
     * Create a new espece
     */
    public Espece createEspece(Espece espece) {
        // Validate designation is not empty
        if (espece.getDesignation() == null || espece.getDesignation().trim().isEmpty()) {
            throw new IllegalArgumentException("La désignation est obligatoire");
        }

        // Check if designation already exists (case-insensitive)
        if (especeRepository.existsByDesignationIgnoreCase(espece.getDesignation())) {
            throw new IllegalArgumentException("Une espèce avec cette désignation existe déjà");
        }

        // Save the espece first
        Espece savedEspece = especeRepository.save(espece);

        // If imageUrl is provided, save it to multimedia table
        if (espece.getImageUrl() != null && !espece.getImageUrl().trim().isEmpty()) {
            Multimedia multimedia = Multimedia.builder()
                    .typeMedia("image")
                    .url(espece.getImageUrl())
                    .espece(savedEspece)
                    .build();
            multimediaRepository.save(multimedia);
        }

        return savedEspece;
    }

    /**
     * Create an espece with parameters (more convenient)
     */
    public Espece createEspece(String designation, String famille) {
        if (designation == null || designation.trim().isEmpty()) {
            throw new IllegalArgumentException("La désignation est obligatoire");
        }

        // Check if designation already exists
        if (especeRepository.existsByDesignationIgnoreCase(designation)) {
            throw new IllegalArgumentException("Une espèce avec cette désignation existe déjà");
        }

        Espece espece = Espece.builder()
                .designation(designation)
                .famille(famille)
                .build();

        return especeRepository.save(espece);
    }

    /**
     * Create an espece with parameters including imageUrl
     */
    public Espece createEspece(String designation, String famille, String imageUrl) {
        if (designation == null || designation.trim().isEmpty()) {
            throw new IllegalArgumentException("La désignation est obligatoire");
        }

        // Check if designation already exists
        if (especeRepository.existsByDesignationIgnoreCase(designation)) {
            throw new IllegalArgumentException("Une espèce avec cette désignation existe déjà");
        }

        Espece espece = Espece.builder()
                .designation(designation)
                .famille(famille)
                .imageUrl(imageUrl)
                .build();

        return this.createEspece(espece); // Use the main createEspece method that handles multimedia
    }

    /**
     * Get all especes
     */
    @Transactional(readOnly = true)
    public List<Espece> getAllEspeces() {
        return especeRepository.findAll();
    }

    /**
     * Get espece by ID
     */
    @Transactional(readOnly = true)
    public Optional<Espece> getEspeceById(Long id) {
        return especeRepository.findById(id);
    }

    /**
     * Get espece by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Espece getEspeceByIdOrThrow(Long id) {
        return especeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée avec l'ID: " + id));
    }

    /**
     * Find espece by designation (exact match, case-insensitive)
     */
    @Transactional(readOnly = true)
    public Optional<Espece> getEspeceByDesignation(String designation) {
        return especeRepository.findByDesignationIgnoreCase(designation);
    }

    /**
     * Search especes by designation (partial match, case-insensitive)
     */
    @Transactional(readOnly = true)
    public List<Espece> searchEspecesByDesignation(String designation) {
        return especeRepository.findByDesignationContainingIgnoreCase(designation);
    }

    /**
     * Get especes by famille (exact match, case-insensitive)
     */
    @Transactional(readOnly = true)
    public List<Espece> getEspecesByFamille(String famille) {
        return especeRepository.findByFamilleIgnoreCase(famille);
    }

    /**
     * Search especes by famille (partial match, case-insensitive)
     */
    @Transactional(readOnly = true)
    public List<Espece> searchEspecesByFamille(String famille) {
        return especeRepository.findByFamilleContainingIgnoreCase(famille);
    }

    /**
     * Get all especes ordered by designation
     */
    @Transactional(readOnly = true)
    public List<Espece> getAllEspecesOrderedByDesignation() {
        return especeRepository.findAllByOrderByDesignationAsc();
    }

    /**
     * Get all especes ordered by famille
     */
    @Transactional(readOnly = true)
    public List<Espece> getAllEspecesOrderedByFamille() {
        return especeRepository.findAllByOrderByFamilleAsc();
    }

    /**
     * Update an espece
     */
    public Espece updateEspece(Long id, Espece updatedEspece) {
        Espece existingEspece = getEspeceByIdOrThrow(id);

        // Update designation if provided
        if (updatedEspece.getDesignation() != null && !updatedEspece.getDesignation().trim().isEmpty()) {
            // Check if new designation already exists (and it's not the same espece)
            if (!updatedEspece.getDesignation().equalsIgnoreCase(existingEspece.getDesignation()) &&
                    especeRepository.existsByDesignationIgnoreCase(updatedEspece.getDesignation())) {
                throw new IllegalArgumentException("Une autre espèce utilise déjà cette désignation");
            }
            existingEspece.setDesignation(updatedEspece.getDesignation());
        }

        // Update famille
        if (updatedEspece.getFamille() != null) {
            existingEspece.setFamille(updatedEspece.getFamille());
        }

        // Update imageUrl
        if (updatedEspece.getImageUrl() != null) {
            existingEspece.setImageUrl(updatedEspece.getImageUrl());
            
            // Update or create multimedia record
            if (!updatedEspece.getImageUrl().trim().isEmpty()) {
                // Find existing multimedia for this espece
                List<Multimedia> existingMultimedia = multimediaRepository.findByEspeceIdEspece(existingEspece.getIdEspece());
                
                if (!existingMultimedia.isEmpty()) {
                    // Update existing multimedia
                    Multimedia multimedia = existingMultimedia.get(0);
                    multimedia.setUrl(updatedEspece.getImageUrl());
                    multimediaRepository.save(multimedia);
                } else {
                    // Create new multimedia record
                    Multimedia multimedia = Multimedia.builder()
                            .typeMedia("image")
                            .url(updatedEspece.getImageUrl())
                            .espece(existingEspece)
                            .build();
                    multimediaRepository.save(multimedia);
                }
            } else {
                // Remove multimedia if imageUrl is empty
                multimediaRepository.deleteByEspeceIdEspece(existingEspece.getIdEspece());
            }
        }

        return especeRepository.save(existingEspece);
    }

    /**
     * Update espece designation
     */
    public Espece updateDesignation(Long id, String newDesignation) {
        if (newDesignation == null || newDesignation.trim().isEmpty()) {
            throw new IllegalArgumentException("La désignation ne peut pas être vide");
        }

        Espece espece = getEspeceByIdOrThrow(id);

        // Check if new designation already exists (and it's not the same espece)
        if (!newDesignation.equalsIgnoreCase(espece.getDesignation()) &&
                especeRepository.existsByDesignationIgnoreCase(newDesignation)) {
            throw new IllegalArgumentException("Une autre espèce utilise déjà cette désignation");
        }

        espece.setDesignation(newDesignation);
        return especeRepository.save(espece);
    }

    /**
     * Update espece famille
     */
    public Espece updateFamille(Long id, String newFamille) {
        Espece espece = getEspeceByIdOrThrow(id);
        espece.setFamille(newFamille);
        return especeRepository.save(espece);
    }

    /**
     * Delete an espece by ID
     * Note: This will fail if the espece is used in components (due to foreign key constraint)
     */
    public void deleteEspece(Long id) {
        if (!especeRepository.existsById(id)) {
            throw new IllegalArgumentException("Espèce non trouvée avec l'ID: " + id);
        }

        try {
            especeRepository.deleteById(id);
        } catch (Exception e) {
            throw new IllegalArgumentException("Impossible de supprimer cette espèce car elle est utilisée dans des composants");
        }
    }

    /**
     * Check if espece exists by ID
     */
    @Transactional(readOnly = true)
    public boolean especeExists(Long id) {
        return especeRepository.existsById(id);
    }

    /**
     * Check if designation exists
     */
    @Transactional(readOnly = true)
    public boolean designationExists(String designation) {
        return especeRepository.existsByDesignationIgnoreCase(designation);
    }

    /**
     * Count especes by famille
     */
    @Transactional(readOnly = true)
    public Long countEspecesByFamille(String famille) {
        return especeRepository.countByFamille(famille);
    }

    /**
     * Get total number of especes
     */
    @Transactional(readOnly = true)
    public long getTotalEspeces() {
        return especeRepository.count();
    }
}