package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Component;
import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComponentRepository extends JpaRepository<Component, Long> {

    // Find all components for a specific produit
    List<Component> findByProduit(Produit produit);

    // Find all components for a produit by produit ID
    List<Component> findByProduitNumPd(Long numPd);

    // Find all components for a specific espece
    List<Component> findByEspece(Espece espece);

    // Find all components for an espece by espece ID
    List<Component> findByEspeceIdEspece(Long idEspece);

    // Find a specific component by produit and espece
    Optional<Component> findByProduitAndEspece(Produit produit, Espece espece);

    // Find components by produit and espece IDs
    Optional<Component> findByProduitNumPdAndEspeceIdEspece(Long numPd, Long idEspece);

    // Find components by unite
    List<Component> findByUnite(String unite);

    // Find components by unite (case-insensitive)
    List<Component> findByUniteIgnoreCase(String unite);

    // Find components by produit and unite
    List<Component> findByProduitNumPdAndUnite(Long numPd, String unite);

    // Calculate total quantity for a produit (sum of all component quantities)
    @Query("SELECT SUM(c.qte) FROM Component c WHERE c.produit.numPd = :numPd")
    Double calculateTotalQuantityForProduit(@Param("numPd") Long numPd);

    // Calculate total quantity for a specific espece in a produit
    @Query("SELECT SUM(c.qte) FROM Component c WHERE c.produit.numPd = :numPd AND c.espece.idEspece = :idEspece")
    Double calculateQuantityForEspeceInProduit(@Param("numPd") Long numPd, @Param("idEspece") Long idEspece);

    // Count components by produit
    Long countByProduitNumPd(Long numPd);

    // Count components by espece
    Long countByEspeceIdEspece(Long idEspece);

    // Check if produit has components
    boolean existsByProduitNumPd(Long numPd);

    // Check if espece is used in any component
    boolean existsByEspeceIdEspece(Long idEspece);

    // Find components with stock available (quantity greater than specified value)
    List<Component> findByQteGreaterThan(Double quantity);
}