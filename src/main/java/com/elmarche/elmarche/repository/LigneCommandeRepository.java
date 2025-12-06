package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.LigneCommande;
import com.elmarche.elmarche.model.Commande;
import com.elmarche.elmarche.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    // Find all lines for a specific commande
    List<LigneCommande> findByCommande(Commande commande);

    // Find all lines for a commande by commande ID
    List<LigneCommande> findByCommandeNumCmd(Long numCmd);

    // Find all lines for a specific product
    List<LigneCommande> findByProduit(Produit produit);

    // Find all lines for a product by product ID
    List<LigneCommande> findByProduitNumPd(Long numPd);

    // Find a specific line by commande and produit
    Optional<LigneCommande> findByCommandeAndProduit(Commande commande, Produit produit);

    // Calculate total price for a commande
    @Query("SELECT SUM(lc.prixLigne) FROM LigneCommande lc WHERE lc.commande.numCmd = :numCmd")
    Double calculateTotalForCommande(@Param("numCmd") Long numCmd);

    // Calculate total quantity for a commande
    @Query("SELECT SUM(lc.qteCmde) FROM LigneCommande lc WHERE lc.commande.numCmd = :numCmd")
    Integer calculateTotalQuantityForCommande(@Param("numCmd") Long numCmd);

    // Get total quantity sold for a product
    @Query("SELECT SUM(lc.qteCmde) FROM LigneCommande lc WHERE lc.produit.numPd = :numPd")
    Integer getTotalQuantitySoldForProduct(@Param("numPd") Long numPd);
}