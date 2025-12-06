package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    // Find by agent (UPDATED: changed from findByAgentVendeurIdAgent to findByAgentVendeurId)
    List<Produit> findByAgentVendeurId(Long agentId);

    // Find by type
    List<Produit> findByTypeIgnoreCase(String type);

    // Find by etat
    List<Produit> findByEtatIgnoreCase(String etat);

    // Find by type and etat
    @Query("SELECT p FROM Produit p WHERE LOWER(p.type) = LOWER(?1) AND LOWER(p.etat) = LOWER(?2)")
    List<Produit> findByTypeAndEtat(String type, String etat);

    // Find by price range
    List<Produit> findByPrixBetween(Double minPrice, Double maxPrice);

    // Find by date production range
    List<Produit> findByDateProductionBetween(Date startDate, Date endDate);

    // Find by agent and type (UPDATED: changed from findByAgentVendeurIdAgentAndType)
    @Query("SELECT p FROM Produit p WHERE p.agentVendeur.id = ?1 AND LOWER(p.type) = LOWER(?2)")
    List<Produit> findByAgentVendeurIdAndType(Long agentId, String type);

    // Find by agent and etat (UPDATED: changed from findByAgentVendeurIdAgentAndEtat)
    @Query("SELECT p FROM Produit p WHERE p.agentVendeur.id = ?1 AND LOWER(p.etat) = LOWER(?2)")
    List<Produit> findByAgentVendeurIdAndEtat(Long agentId, String etat);

    // Find fresh products
    @Query("SELECT p FROM Produit p WHERE LOWER(p.etat) = 'frais'")
    List<Produit> findFreshProducts();

    // Find available products
    @Query("SELECT p FROM Produit p WHERE p.prix > 0")
    List<Produit> findAvailableProducts();

    // Ordered queries
    List<Produit> findAllByOrderByPrixAsc();
    List<Produit> findAllByOrderByPrixDesc();
    List<Produit> findAllByOrderByDateProductionDesc();

    // Count by agent (UPDATED: changed from countByAgentVendeurIdAgent)
    Long countByAgentVendeurId(Long agentId);

    // Count by type
    Long countByType(String type);

    // Count by etat
    Long countByEtat(String etat);

    // Find products that have components with quantity > 0 (available stock)
    @Query("SELECT DISTINCT p FROM Produit p " +
           "JOIN p.components c " +
           "WHERE c.qte > 0")
    List<Produit> findProduitsWithAvailableComponents();

    // Paginated version - find products with available components
    @Query("SELECT DISTINCT p FROM Produit p " +
           "JOIN p.components c " +
           "WHERE c.qte > 0")
    Page<Produit> findProduitsWithAvailableComponents(Pageable pageable);

    // Find all packs (products that have components)
    @Query("SELECT DISTINCT p FROM Produit p " +
           "WHERE SIZE(p.components) > 0")
    List<Produit> findAllPacks();

    // Find all single species products (products with no components)
    @Query("SELECT p FROM Produit p " +
           "WHERE SIZE(p.components) = 0")
    List<Produit> findAllSingleSpeciesProducts();

    // Find packs that contain a specific espece
    @Query("SELECT DISTINCT p FROM Produit p " +
           "JOIN p.components c " +
           "JOIN c.espece e " +
           "WHERE e.id = ?1")
    List<Produit> findPacksContainingEspece(Long especeId);
}