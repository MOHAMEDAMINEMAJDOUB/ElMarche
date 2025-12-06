package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Commande;
import com.elmarche.elmarche.model.LigneCommande;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.model.User;
import com.elmarche.elmarche.model.UserRole;
import com.elmarche.elmarche.repository.CommandeRepository;
import com.elmarche.elmarche.repository.LigneCommandeRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import com.elmarche.elmarche.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final UserRepository userRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final ProduitRepository produitRepository;

    /**
     * Create a new commande
     */
    public Commande createCommande(Commande commande) {
        // Validate client exists and has CLIENT role
        if (commande.getClient() == null || commande.getClient().getId() == null) {
            throw new IllegalArgumentException("Le client est obligatoire");
        }

        User client = userRepository.findById(commande.getClient().getId())
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé"));

        if (client.getRole() != UserRole.CLIENT) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle CLIENT");
        }

        commande.setClient(client);

        // Validate agent if provided
        if (commande.getAgentVendeur() != null && commande.getAgentVendeur().getId() != null) {
            User agent = userRepository.findById(commande.getAgentVendeur().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé"));

            if (agent.getRole() != UserRole.AGENT_VENDEUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
            }
            commande.setAgentVendeur(agent);
        }

        // Validate livreur if provided
        if (commande.getLivreur() != null && commande.getLivreur().getId() != null) {
            User livreur = userRepository.findById(commande.getLivreur().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Livreur non trouvé"));

            if (livreur.getRole() != UserRole.LIVREUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle LIVREUR");
            }
            commande.setLivreur(livreur);
        }

        // Set default values if not provided
        if (commande.getDateCmd() == null) {
            commande.setDateCmd(new Date());
        }

        if (commande.getEtatCmd() == null) {
            commande.setEtatCmd("en_attente");
        }

        // Validate dates
        if (commande.getDateLivraisonPrevue() != null &&
                commande.getDateCmd().after(commande.getDateLivraisonPrevue())) {
            throw new IllegalArgumentException("La date de livraison prévue doit être après la date de commande");
        }

        return commandeRepository.save(commande);
    }

    /**
     * Create a commande with IDs (more convenient)
     */
    public Commande createCommande(Long clientId, Long agentId, Date dateLivraisonPrevue,
                                   String lieuLivraison, String typeEmballage) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé avec l'ID: " + clientId));

        if (client.getRole() != UserRole.CLIENT) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle CLIENT");
        }

        User agent = null;
        if (agentId != null) {
            agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé avec l'ID: " + agentId));

            if (agent.getRole() != UserRole.AGENT_VENDEUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
            }
        }

        Commande commande = Commande.builder()
                .client(client)
                .agentVendeur(agent)
                .dateCmd(new Date())
                .dateLivraisonPrevue(dateLivraisonPrevue)
                .lieuLivraison(lieuLivraison)
                .typeEmballage(typeEmballage)
                .etatCmd("en_attente")  // Toutes les nouvelles commandes commencent en attente
                .remise(0.0)
                .build();

        return commandeRepository.save(commande);
    }

    /**
     * Create commande from client cart
     */
    public Commande createCommandeFromCart(Long clientId, Long vendeurId, 
                                          List<Map<String, Object>> cartItems,
                                          String lieuLivraison, String typeEmballage) {
        // Validate stock availability first
        if (cartItems != null && !cartItems.isEmpty()) {
            validateStockAvailability(cartItems);
        }
        
        // Validate client
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé avec l'ID: " + clientId));
        
        if (client.getRole() != UserRole.CLIENT) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle CLIENT");
        }

        // Find vendeur (agent)
        User vendeur = null;
        if (vendeurId != null) {
            vendeur = userRepository.findById(vendeurId)
                    .orElseThrow(() -> new IllegalArgumentException("Vendeur non trouvé avec l'ID: " + vendeurId));
            
            if (vendeur.getRole() != UserRole.AGENT_VENDEUR) {
                throw new IllegalArgumentException("Le vendeur doit avoir le rôle AGENT_VENDEUR");
            }
        }

        // Create commande with PENDING status
        Commande commande = Commande.builder()
                .client(client)
                .agentVendeur(vendeur)
                .dateCmd(new Date())
                .lieuLivraison(lieuLivraison)
                .typeEmballage(typeEmballage != null ? typeEmballage : "Standard")
                .etatCmd("en_attente") // PENDING status
                .remise(0.0)
                .build();

        // Save commande first
        Commande savedCommande = commandeRepository.save(commande);
        
        // Create lignes de commande from cart items
        if (cartItems != null && !cartItems.isEmpty()) {
            for (Map<String, Object> item : cartItems) {
                System.out.println("Processing cart item: " + item);
                
                // Handle both frontend field names (productId/quantity) and backend names (produitId/quantite)
                final Long produitId;
                Object produitIdObj = item.get("produitId");
                Object productIdObj = item.get("productId");
                
                if (produitIdObj != null) {
                    try {
                        produitId = Long.valueOf(produitIdObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid produitId format: " + produitIdObj);
                    }
                } else if (productIdObj != null) {
                    try {
                        produitId = Long.valueOf(productIdObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid productId format: " + productIdObj);
                    }
                } else {
                    throw new IllegalArgumentException("Product ID is required in cart items");
                }
                
                Integer quantite = null;
                Object quantiteObj = item.get("quantite");
                Object quantityObj = item.get("quantity");
                
                if (quantiteObj != null) {
                    try {
                        quantite = Integer.valueOf(quantiteObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid quantite format: " + quantiteObj);
                    }
                } else if (quantityObj != null) {
                    try {
                        quantite = Integer.valueOf(quantityObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid quantity format: " + quantityObj);
                    }
                } else {
                    throw new IllegalArgumentException("Quantity is required in cart items");
                }
                
                Double prix = null;
                Object prixObj = item.get("prix");
                Object priceObj = item.get("price");
                
                if (prixObj != null) {
                    try {
                        prix = Double.valueOf(prixObj.toString());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid prix format: " + prixObj + ", using product price fallback");
                        prix = null; // Will trigger fallback below
                    }
                } else if (priceObj != null) {
                    try {
                        prix = Double.valueOf(priceObj.toString());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid price format: " + priceObj + ", using product price fallback");
                        prix = null; // Will trigger fallback below
                    }
                }
                
                // Fallback: get price from product if not provided or invalid
                if (prix == null) {
                    Produit produitForPrice = produitRepository.findById(produitId).orElse(null);
                    prix = (produitForPrice != null) ? produitForPrice.getPrix() : 0.0;
                    System.out.println("Using fallback price: " + prix + " for product " + produitId);
                }
                
                // Find produit
                Produit produit = produitRepository.findById(produitId)
                        .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));
                
                // Create ligne commande
                LigneCommande ligneCommande = LigneCommande.builder()
                        .commande(savedCommande)
                        .produit(produit)
                        .qteCmde(quantite)
                        .prixLigne(prix * quantite)
                        .build();
                
                ligneCommandeRepository.save(ligneCommande);
                
                // Decrease product stock after successful order line creation
                decreaseProductStock(produitId, Double.valueOf(quantite));
            }
        }
        
        return savedCommande;
    }

    /**
     * Create commande from cart for guest users (non-registered users)
     * This method creates a temporary user record or handles the order without user registration
     */
    public Commande createCommandeFromCartForGuest(Map<String, Object> guestInfo, 
                                                  List<Map<String, Object>> cartItems,
                                                  String lieuLivraison, String typeEmballage) {
        
        // Validate stock availability first
        if (cartItems != null && !cartItems.isEmpty()) {
            validateStockAvailability(cartItems);
        }
        
        // For guest users, we'll create the commande without a user reference
        // and store guest information in the delivery location and notes
        
        String guestDetails = String.format("Commande invité - %s %s, Tél: %s, Email: %s", 
            guestInfo.get("prenom"), guestInfo.get("nom"), 
            guestInfo.get("telephone"), 
            guestInfo.getOrDefault("email", "Non fourni"));
        
        String fullLieuLivraison = lieuLivraison + " | " + guestDetails;
        
        // Create commande without client reference for guest orders
        Commande commande = Commande.builder()
                .client(null) // No client for guest orders
                .agentVendeur(null) // Will be assigned when order is processed
                .dateCmd(new Date())
                .lieuLivraison(fullLieuLivraison)
                .typeEmballage(typeEmballage != null ? typeEmballage : "Standard")
                .etatCmd("en_attente") // Same status as regular orders for vendor interface
                .remise(0.0)
                .build();

        // Save commande first
        Commande savedCommande = commandeRepository.save(commande);
        
        // Create lignes de commande from cart items
        if (cartItems != null && !cartItems.isEmpty()) {
            for (Map<String, Object> item : cartItems) {
                System.out.println("Processing guest cart item: " + item);
                
                // Handle both frontend field names (productId/quantity) and backend names (produitId/quantite)
                final Long produitId;
                Object produitIdObj = item.get("produitId");
                Object productIdObj = item.get("productId");
                
                if (produitIdObj != null) {
                    try {
                        produitId = Long.valueOf(produitIdObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid produitId format: " + produitIdObj);
                    }
                } else if (productIdObj != null) {
                    try {
                        produitId = Long.valueOf(productIdObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid productId format: " + productIdObj);
                    }
                } else {
                    throw new IllegalArgumentException("Product ID is required in cart items");
                }
                
                Integer quantite = null;
                Object quantiteObj = item.get("quantite");
                Object quantityObj = item.get("quantity");
                
                if (quantiteObj != null) {
                    try {
                        quantite = Integer.valueOf(quantiteObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid quantite format: " + quantiteObj);
                    }
                } else if (quantityObj != null) {
                    try {
                        quantite = Integer.valueOf(quantityObj.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid quantity format: " + quantityObj);
                    }
                } else {
                    throw new IllegalArgumentException("Quantity is required in cart items");
                }
                
                Double prix = null;
                Object prixObj = item.get("prix");
                Object priceObj = item.get("price");
                
                if (prixObj != null) {
                    try {
                        prix = Double.valueOf(prixObj.toString());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid prix format: " + prixObj + ", using product price fallback");
                        prix = null; // Will trigger fallback below
                    }
                } else if (priceObj != null) {
                    try {
                        prix = Double.valueOf(priceObj.toString());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid price format: " + priceObj + ", using product price fallback");
                        prix = null; // Will trigger fallback below
                    }
                }
                
                // Fallback: get price from product if not provided or invalid
                if (prix == null) {
                    Produit produitForPrice = produitRepository.findById(produitId).orElse(null);
                    prix = (produitForPrice != null) ? produitForPrice.getPrix() : 0.0;
                    System.out.println("Using fallback price: " + prix + " for product " + produitId);
                }
                
                // Find produit
                Produit produit = produitRepository.findById(produitId)
                        .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));
                
                // Create ligne commande
                LigneCommande ligneCommande = LigneCommande.builder()
                        .commande(savedCommande)
                        .produit(produit)
                        .qteCmde(quantite)
                        .prixLigne(prix * quantite)
                        .build();
                
                ligneCommandeRepository.save(ligneCommande);
                
                // Decrease product stock after successful guest order line creation
                decreaseProductStock(produitId, Double.valueOf(quantite));
            }
        }
        
        return savedCommande;
    }

    /**
     * Confirm commande by vendor - change status from "en_attente" to "en_cours"
     */
    public Commande confirmCommande(Long commandeId, Long vendeurId, String notes) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'ID: " + commandeId));
        
        // Verify current status - only "en_attente" commandes can be confirmed
        if (!"en_attente".equals(commande.getEtatCmd())) {
            throw new IllegalArgumentException("La commande doit être en attente pour être confirmée. Statut actuel: " + commande.getEtatCmd());
        }
        
        // Verify vendor exists and has correct role
        User vendeur = userRepository.findById(vendeurId)
                .orElseThrow(() -> new IllegalArgumentException("Vendeur non trouvé avec l'ID: " + vendeurId));
        
        if (vendeur.getRole() != UserRole.AGENT_VENDEUR) {
            throw new IllegalArgumentException("Seul un agent vendeur peut confirmer une commande");
        }
        
        // Assign vendor to commande if not already assigned
        if (commande.getAgentVendeur() == null) {
            commande.setAgentVendeur(vendeur);
        } else {
            // Verify vendor authorization for assigned commandes
            if (!commande.getAgentVendeur().getId().equals(vendeurId)) {
                throw new IllegalArgumentException("Seul le vendeur assigné peut confirmer cette commande");
            }
        }
        
        // Update status from "en_attente" to "en_cours"
        commande.setEtatCmd("en_cours");
        
        // Set confirmation date
        if (commande.getDateLivraisonPrevue() == null) {
            // If no delivery date set, set it to 3 days from now by default
            Date deliveryDate = new Date(System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000));
            commande.setDateLivraisonPrevue(deliveryDate);
        }
        
        return commandeRepository.save(commande);
    }

    /**
     * Get pending commandes for a vendor
     */
    public List<Commande> getPendingCommandesForVendeur(Long vendeurId) {
        return commandeRepository.findByAgentVendeurIdAndEtatCmd(vendeurId, "en_attente");
    }

    // Méthode supprimée car en doublon avec la méthode existante getCommandesByClientId

    /**
     * Get commandes by status
     */
    public List<Commande> getCommandesByStatus(String status) {
        return commandeRepository.findByEtatCmd(status);
    }

    /**
     * Cancel commande
     */
    public Commande cancelCommande(Long commandeId, String reason) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'ID: " + commandeId));
        
        if ("livree".equals(commande.getEtatCmd())) {
            throw new IllegalArgumentException("Une commande livrée ne peut pas être annulée");
        }
        
        commande.setEtatCmd("annulee");
        
        return commandeRepository.save(commande);
    }

    /**
     * Get all commandes
     */
    @Transactional(readOnly = true)
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAll();
    }

    /**
     * Get commande by ID
     */
    @Transactional(readOnly = true)
    public Optional<Commande> getCommandeById(Long id) {
        return commandeRepository.findById(id);
    }

    /**
     * Get commande by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Commande getCommandeByIdOrThrow(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'ID: " + id));
    }

    /**
     * Get all commandes for a client
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByClientId(Long clientId) {
        return commandeRepository.findByClientId(clientId);
    }

    /**
     * Get all commandes validated by an agent
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByAgentId(Long agentId) {
        return commandeRepository.findByAgentVendeurId(agentId);
    }

    /**
     * Get all commandes assigned to a livreur
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByLivreurId(Long livreurId) {
        return commandeRepository.findByLivreurId(livreurId);
    }

    /**
     * Get commandes by state
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByEtat(String etatCmd) {
        return commandeRepository.findByEtatCmd(etatCmd);
    }

    /**
     * Get commandes by date range
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByDateRange(Date startDate, Date endDate) {
        return commandeRepository.findByDateCmdBetween(startDate, endDate);
    }

    /**
     * Get commandes with delivery date in range
     */
    @Transactional(readOnly = true)
    public List<Commande> getCommandesByDeliveryDateRange(Date startDate, Date endDate) {
        return commandeRepository.findByDateLivraisonPrevueBetween(startDate, endDate);
    }

    /**
     * Get late deliveries
     */
    @Transactional(readOnly = true)
    public List<Commande> getLateDeliveries() {
        return commandeRepository.findLateDeliveries();
    }

    /**
     * Get pending commandes (not yet delivered)
     */
    @Transactional(readOnly = true)
    public List<Commande> getPendingCommandes() {
        return commandeRepository.findPendingCommandes();
    }

    /**
     * Update a commande
     */
    public Commande updateCommande(Long id, Commande updatedCommande) {
        Commande existingCommande = getCommandeByIdOrThrow(id);

        // Update client if provided
        if (updatedCommande.getClient() != null && updatedCommande.getClient().getId() != null) {
            User client = userRepository.findById(updatedCommande.getClient().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Client non trouvé"));

            if (client.getRole() != UserRole.CLIENT) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle CLIENT");
            }
            existingCommande.setClient(client);
        }

        // Update agent if provided
        if (updatedCommande.getAgentVendeur() != null && updatedCommande.getAgentVendeur().getId() != null) {
            User agent = userRepository.findById(updatedCommande.getAgentVendeur().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé"));

            if (agent.getRole() != UserRole.AGENT_VENDEUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
            }
            existingCommande.setAgentVendeur(agent);
        }

        // Update livreur if provided
        if (updatedCommande.getLivreur() != null && updatedCommande.getLivreur().getId() != null) {
            User livreur = userRepository.findById(updatedCommande.getLivreur().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Livreur non trouvé"));

            if (livreur.getRole() != UserRole.LIVREUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle LIVREUR");
            }
            existingCommande.setLivreur(livreur);
        }

        // Update other fields
        if (updatedCommande.getDateLivraisonPrevue() != null) {
            existingCommande.setDateLivraisonPrevue(updatedCommande.getDateLivraisonPrevue());
        }
        if (updatedCommande.getDateLivraisonEffectif() != null) {
            existingCommande.setDateLivraisonEffectif(updatedCommande.getDateLivraisonEffectif());
        }
        if (updatedCommande.getLieuLivraison() != null) {
            existingCommande.setLieuLivraison(updatedCommande.getLieuLivraison());
        }
        if (updatedCommande.getTypeEmballage() != null) {
            existingCommande.setTypeEmballage(updatedCommande.getTypeEmballage());
        }
        if (updatedCommande.getEtatCmd() != null) {
            existingCommande.setEtatCmd(updatedCommande.getEtatCmd());
        }
        if (updatedCommande.getRemise() != null) {
            existingCommande.setRemise(updatedCommande.getRemise());
        }

        return commandeRepository.save(existingCommande);
    }

    /**
     * Update commande state
     */
    public Commande updateEtat(Long id, String newEtat) {
        Commande commande = getCommandeByIdOrThrow(id);
        commande.setEtatCmd(newEtat);

        // If marked as delivered, set effective delivery date
        if ("livrée".equalsIgnoreCase(newEtat) && commande.getDateLivraisonEffectif() == null) {
            commande.setDateLivraisonEffectif(new Date());
        }

        return commandeRepository.save(commande);
    }

    /**
     * Assign agent to commande (validate/approve)
     */
    public Commande assignAgent(Long commandeId, Long agentId) {
        Commande commande = getCommandeByIdOrThrow(commandeId);
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé avec l'ID: " + agentId));

        if (agent.getRole() != UserRole.AGENT_VENDEUR) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
        }

        commande.setAgentVendeur(agent);
        return commandeRepository.save(commande);
    }

    /**
     * Assign livreur to commande
     */
    public Commande assignLivreur(Long commandeId, Long livreurId) {
        Commande commande = getCommandeByIdOrThrow(commandeId);
        User livreur = userRepository.findById(livreurId)
                .orElseThrow(() -> new IllegalArgumentException("Livreur non trouvé avec l'ID: " + livreurId));

        if (livreur.getRole() != UserRole.LIVREUR) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle LIVREUR");
        }

        commande.setLivreur(livreur);
        
        // Change status to "en_charge" when deliverer takes the order
        // This prevents other deliverers from seeing this order
        if ("en_cours".equals(commande.getEtatCmd())) {
            commande.setEtatCmd("en_charge");
        }
        
        return commandeRepository.save(commande);
    }

    /**
     * Unassign livreur from commande
     * Returns the order to "en_cours" status so other deliverers can take it
     */
    public Commande unassignLivreur(Long commandeId) {
        Commande commande = getCommandeByIdOrThrow(commandeId);
        
        // Only allow unassigning if order is currently "en_charge"
        if (!"en_charge".equals(commande.getEtatCmd())) {
            throw new IllegalArgumentException("Seules les commandes en charge peuvent être désassignées");
        }
        
        // Remove deliverer assignment
        commande.setLivreur(null);
        
        // Return status to "en_cours" so other deliverers can see it
        commande.setEtatCmd("en_cours");
        
        return commandeRepository.save(commande);
    }

    /**
     * Mark commande as delivered
     */
    public Commande markAsDelivered(Long id) {
        Commande commande = getCommandeByIdOrThrow(id);
        commande.setEtatCmd("livrée");
        commande.setDateLivraisonEffectif(new Date());
        return commandeRepository.save(commande);
    }

    /**
     * Delete a commande by ID
     */
    public void deleteCommande(Long id) {
        if (!commandeRepository.existsById(id)) {
            throw new IllegalArgumentException("Commande non trouvée avec l'ID: " + id);
        }
        commandeRepository.deleteById(id);
    }

    /**
     * Check if commande exists by ID
     */
    @Transactional(readOnly = true)
    public boolean commandeExists(Long id) {
        return commandeRepository.existsById(id);
    }

    /**
     * Count commandes by client
     */
    @Transactional(readOnly = true)
    public Long countCommandesByClient(Long clientId) {
        return commandeRepository.countByClientId(clientId);
    }

    /**
     * Count commandes by agent
     */
    @Transactional(readOnly = true)
    public Long countCommandesByAgent(Long agentId) {
        return commandeRepository.countByAgentVendeurId(agentId);
    }

    /**
     * Count commandes by livreur
     */
    @Transactional(readOnly = true)
    public Long countCommandesByLivreur(Long livreurId) {
        return commandeRepository.countByLivreurId(livreurId);
    }

    /**
     * Count commandes by state
     */
    @Transactional(readOnly = true)
    public Long countCommandesByEtat(String etatCmd) {
        return commandeRepository.countByEtatCmd(etatCmd);
    }

    /**
     * Get total number of commandes
     */
    @Transactional(readOnly = true)
    public long getTotalCommandes() {
        return commandeRepository.count();
    }

    /**
     * Decrease stock after order placement
     */
    private void decreaseProductStock(Long produitId, Double quantity) {
        Produit produit = produitRepository.findById(produitId)
            .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé: " + produitId));
        
        Integer currentStock = produit.getStockQuantity() != null ? produit.getStockQuantity() : 0;
        Integer quantityToDecrease = quantity.intValue();
        
        if (currentStock < quantityToDecrease) {
            throw new IllegalStateException("Stock insuffisant pour le produit " + produit.getType() + 
                                          ". Disponible: " + currentStock + ", Demandé: " + quantityToDecrease);
        }
        
        produit.setStockQuantity(currentStock - quantityToDecrease);
        produitRepository.save(produit);
    }

    /**
     * Validate stock availability for cart items
     */
    private void validateStockAvailability(List<Map<String, Object>> cartItems) {
        for (Map<String, Object> item : cartItems) {
            // Handle both frontend field names (productId/quantity) and backend names (produitId/quantite)
            final Long produitId;
            Object produitIdObj = item.get("produitId");
            Object productIdObj = item.get("productId");
            
            if (produitIdObj != null) {
                produitId = Long.valueOf(produitIdObj.toString());
            } else if (productIdObj != null) {
                produitId = Long.valueOf(productIdObj.toString());
            } else {
                throw new IllegalArgumentException("produitId manquant dans l'item: " + item);
            }
            
            final Double quantite;
            Object quantiteObj = item.get("quantite");
            Object quantityObj = item.get("quantity");
            
            if (quantiteObj != null) {
                quantite = Double.valueOf(quantiteObj.toString());
            } else if (quantityObj != null) {
                quantite = Double.valueOf(quantityObj.toString());
            } else {
                throw new IllegalArgumentException("quantité manquante dans l'item: " + item);
            }
            
            Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé: " + produitId));
            
            Integer currentStock = produit.getStockQuantity() != null ? produit.getStockQuantity() : 0;
            
            if (currentStock < quantite.intValue()) {
                throw new IllegalStateException("Stock insuffisant pour le produit " + produit.getType() + 
                                              ". Disponible: " + currentStock + ", Demandé: " + quantite.intValue());
            }
        }
    }
}