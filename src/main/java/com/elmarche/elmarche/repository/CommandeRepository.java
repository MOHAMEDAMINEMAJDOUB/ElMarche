package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    // Find by client
    List<Commande> findByClientId(Long clientId);

    // Find by agent
    List<Commande> findByAgentVendeurId(Long agentId);

    // Find by agent and status
    List<Commande> findByAgentVendeurIdAndEtatCmd(Long agentId, String etatCmd);

    // Find by livreur
    List<Commande> findByLivreurId(Long livreurId);

    // Find by state
    List<Commande> findByEtatCmd(String etatCmd);

    // Find by date range
    List<Commande> findByDateCmdBetween(Date startDate, Date endDate);

    // Find by delivery date range
    List<Commande> findByDateLivraisonPrevueBetween(Date startDate, Date endDate);

    // Find late deliveries
    @Query("SELECT c FROM Commande c WHERE c.dateLivraisonPrevue < CURRENT_DATE AND c.dateLivraisonEffectif IS NULL")
    List<Commande> findLateDeliveries();

    // Find pending commandes (with status "en_attente")
    @Query("SELECT c FROM Commande c WHERE c.etatCmd = 'en_attente'")
    List<Commande> findPendingCommandes();

    // Count by client
    Long countByClientId(Long clientId);

    // Count by agent
    Long countByAgentVendeurId(Long agentId);

    // Count by livreur
    Long countByLivreurId(Long livreurId);

    // Count by state
    Long countByEtatCmd(String etatCmd);
}