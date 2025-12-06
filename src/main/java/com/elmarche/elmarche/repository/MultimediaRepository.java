package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Multimedia;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.model.Espece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MultimediaRepository extends JpaRepository<Multimedia, Long> {

    // Find all multimedia for a specific produit
    List<Multimedia> findByProduit(Produit produit);

    // Find all multimedia for a produit by produit ID
    List<Multimedia> findByProduitNumPd(Long numPd);

    // Find multimedia by type (image, video, etc.)
    List<Multimedia> findByTypeMedia(String typeMedia);

    // Find multimedia by type (case-insensitive)
    List<Multimedia> findByTypeMediaIgnoreCase(String typeMedia);

    // Find multimedia by produit and type
    List<Multimedia> findByProduitNumPdAndTypeMedia(Long numPd, String typeMedia);

    // Find multimedia by URL
    List<Multimedia> findByUrl(String url);

    // Find multimedia containing URL substring
    List<Multimedia> findByUrlContaining(String urlPart);

    // Count multimedia by produit
    Long countByProduitNumPd(Long numPd);

    // Count multimedia by type
    Long countByTypeMedia(String typeMedia);

    // Check if produit has multimedia
    boolean existsByProduitNumPd(Long numPd);

    // Check if produit has multimedia of specific type
    boolean existsByProduitNumPdAndTypeMedia(Long numPd, String typeMedia);

    // Find all multimedia for a specific espèce
    List<Multimedia> findByEspece(Espece espece);

    // Find all multimedia for an espèce by espèce ID
    List<Multimedia> findByEspeceIdEspece(Long idEspece);

    // Find multimedia by espèce and type
    List<Multimedia> findByEspeceIdEspeceAndTypeMedia(Long idEspece, String typeMedia);

    // Count multimedia by espèce
    Long countByEspeceIdEspece(Long idEspece);

    // Check if espèce has multimedia
    boolean existsByEspeceIdEspece(Long idEspece);

    // Check if espèce has multimedia of specific type
    boolean existsByEspeceIdEspeceAndTypeMedia(Long idEspece, String typeMedia);

    // Delete multimedia by espèce
    void deleteByEspeceIdEspece(Long idEspece);
}