package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Commande;
import com.elmarche.elmarche.service.CommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class CommandeController {

    private final CommandeService commandeService;
    /**
     * Create a new commande
     * POST /api/commandes
     */
    @PostMapping
    public ResponseEntity<?> createCommande(@Valid @RequestBody Commande commande) {
        try {
            Commande createdCommande = commandeService.createCommande(commande);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCommande);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Create a commande with IDs (more convenient)
     * POST /api/commandes/create
     * Body: { "clientId": 1, "agentId": 2, "dateLivraisonPrevue": "2025-12-31", "lieuLivraison": "...", "typeEmballage": "..." }
     */
    @PostMapping("/create")
    public ResponseEntity<?> createCommandeWithIds(@RequestBody Map<String, Object> request) {
        try {
            Long clientId = Long.valueOf(request.get("clientId").toString());
            Long agentId = request.get("agentId") != null ? Long.valueOf(request.get("agentId").toString()) : null;

            // ✅ CORRECTION : Parser correctement la date
            Date dateLivraisonPrevue = null;
            if (request.get("dateLivraisonPrevue") != null) {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    dateLivraisonPrevue = dateFormat.parse(request.get("dateLivraisonPrevue").toString());
                } catch (ParseException e) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Format de date invalide. Utilisez le format: yyyy-MM-dd");
                }
            }

            String lieuLivraison = request.get("lieuLivraison") != null ? request.get("lieuLivraison").toString() : null;
            String typeEmballage = request.get("typeEmballage") != null ? request.get("typeEmballage").toString() : null;

            Commande createdCommande = commandeService.createCommande(clientId, agentId, dateLivraisonPrevue,
                    lieuLivraison, typeEmballage);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCommande);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    /**
     * Get all commandes
     * GET /api/commandes
     */
    @GetMapping
    public ResponseEntity<?> getAllCommandes() {
        try {
            List<Commande> commandes = commandeService.getAllCommandes();
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée");
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get commande by ID
     * GET /api/commandes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCommandeById(@PathVariable Long id) {
        try {
            Commande commande = commandeService.getCommandeById(id)
                    .orElseThrow(() -> new RuntimeException("Commande avec l'ID " + id + " n'existe pas"));
            return ResponseEntity.ok(commande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all commandes for a client
     * GET /api/commandes/client/{clientId}
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<?> getCommandesByClientId(@PathVariable Long clientId) {
        try {
            List<Commande> commandes = commandeService.getCommandesByClientId(clientId);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée pour le client avec l'ID: " + clientId);
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get all commandes validated by an agent
     * GET /api/commandes/agent/{agentId}
     */
    @GetMapping("/agent/{agentId}")
    public ResponseEntity<?> getCommandesByAgentId(@PathVariable Long agentId) {
        try {
            List<Commande> commandes = commandeService.getCommandesByAgentId(agentId);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée pour l'agent avec l'ID: " + agentId);
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get commandes by state
     * GET /api/commandes/etat/{etatCmd}
     */
    @GetMapping("/etat/{etatCmd}")
    public ResponseEntity<?> getCommandesByEtat(@PathVariable String etatCmd) {
        try {
            List<Commande> commandes = commandeService.getCommandesByEtat(etatCmd);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée avec l'état: " + etatCmd);
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get commandes by date range
     * GET /api/commandes/date-range?start=2025-01-01&end=2025-12-31
     */
    @GetMapping("/date-range")
    public ResponseEntity<?> getCommandesByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        try {
            List<Commande> commandes = commandeService.getCommandesByDateRange(start, end);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée dans la période spécifiée");
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get commandes with delivery date in range
     * GET /api/commandes/delivery-range?start=2025-01-01&end=2025-12-31
     */
    @GetMapping("/delivery-range")
    public ResponseEntity<?> getCommandesByDeliveryDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        try {
            List<Commande> commandes = commandeService.getCommandesByDeliveryDateRange(start, end);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée avec livraison dans la période spécifiée");
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get late deliveries
     * GET /api/commandes/late-deliveries
     */
    @GetMapping("/late-deliveries")
    public ResponseEntity<?> getLateDeliveries() {
        try {
            List<Commande> commandes = commandeService.getLateDeliveries();
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune livraison en retard trouvée");
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Get pending commandes (not yet delivered)
     * GET /api/commandes/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingCommandes() {
        try {
            List<Commande> commandes = commandeService.getPendingCommandes();
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande en attente trouvée");
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Update a commande
     * PUT /api/commandes/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCommande(
            @PathVariable Long id,
            @Valid @RequestBody Commande commande) {
        try {
            Commande updatedCommande = commandeService.updateCommande(id, commande);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de mettre à jour. " + e.getMessage());
        }
    }
    /**
     * Update commande state
     * PATCH /api/commandes/{id}/etat
     * Body: { "etat": "livrée" }
     */
    @PatchMapping("/{id}/etat")
    public ResponseEntity<?> updateEtat(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String etat = request.get("etat");
            if (etat == null || etat.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("L'état ne peut pas être vide");
            }
            Commande updatedCommande = commandeService.updateEtat(id, etat);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    /**
     * Assign agent to commande
     * PATCH /api/commandes/{commandeId}/assign-agent/{agentId}
     */
    @PatchMapping("/{commandeId}/assign-agent/{agentId}")
    public ResponseEntity<?> assignAgent(
            @PathVariable Long commandeId,
            @PathVariable Long agentId) {
        try {
            Commande updatedCommande = commandeService.assignAgent(commandeId, agentId);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible d'assigner l'agent. " + e.getMessage());
        }
    }
    /**
     * Mark commande as delivered
     * PATCH /api/commandes/{id}/deliver
     */
    @PatchMapping("/{id}/deliver")
    public ResponseEntity<?> markAsDelivered(@PathVariable Long id) {
        try {
            Commande updatedCommande = commandeService.markAsDelivered(id);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de marquer comme livrée. " + e.getMessage());
        }
    }
    /**
     * Delete a commande
     * DELETE /api/commandes/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCommande(@PathVariable Long id) {
        try {
            commandeService.deleteCommande(id);
            return ResponseEntity.ok("Commande supprimée avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer. Commande avec l'ID " + id + " n'existe pas");
        }
    }
    /**
     * Count commandes by client
     * GET /api/commandes/count/client/{clientId}
     */
    @GetMapping("/count/client/{clientId}")
    public ResponseEntity<?> countCommandesByClient(@PathVariable Long clientId) {
        try {
            Long count = commandeService.countCommandesByClient(clientId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count commandes by agent
     * GET /api/commandes/count/agent/{agentId}
     */
    @GetMapping("/count/agent/{agentId}")
    public ResponseEntity<?> countCommandesByAgent(@PathVariable Long agentId) {
        try {
            Long count = commandeService.countCommandesByAgent(agentId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Count commandes by state
     * GET /api/commandes/count/etat/{etatCmd}
     */
    @GetMapping("/count/etat/{etatCmd}")
    public ResponseEntity<?> countCommandesByEtat(@PathVariable String etatCmd) {
        try {
            Long count = commandeService.countCommandesByEtat(etatCmd);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get total number of commandes
     * GET /api/commandes/count
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalCommandes() {
        try {
            long count = commandeService.getTotalCommandes();
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Get all commandes assigned to a livreur
     * GET /api/commandes/livreur/{livreurId}
     */
    @GetMapping("/livreur/{livreurId}")
    public ResponseEntity<?> getCommandesByLivreurId(@PathVariable Long livreurId) {
        try {
            List<Commande> commandes = commandeService.getCommandesByLivreurId(livreurId);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée pour le livreur avec l'ID: " + livreurId);
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Assign livreur to commande
     * PATCH /api/commandes/{commandeId}/assign-livreur/{livreurId}
     */
    @PatchMapping("/{commandeId}/assign-livreur/{livreurId}")
    public ResponseEntity<?> assignLivreur(
            @PathVariable Long commandeId,
            @PathVariable Long livreurId) {
        try {
            Commande updatedCommande = commandeService.assignLivreur(commandeId, livreurId);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible d'assigner le livreur. " + e.getMessage());
        }
    }

    /**
     * Unassign livreur from commande
     * PATCH /api/commandes/{commandeId}/unassign-livreur
     */
    @PatchMapping("/{commandeId}/unassign-livreur")
    public ResponseEntity<?> unassignLivreur(@PathVariable Long commandeId) {
        try {
            Commande updatedCommande = commandeService.unassignLivreur(commandeId);
            return ResponseEntity.ok(updatedCommande);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de désassigner le livreur. " + e.getMessage());
        }
    }

    /**
     * Count commandes by livreur
     * GET /api/commandes/count/livreur/{livreurId}
     */
    @GetMapping("/count/livreur/{livreurId}")
    public ResponseEntity<?> countCommandesByLivreur(@PathVariable Long livreurId) {
        try {
            Long count = commandeService.countCommandesByLivreur(livreurId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Create commande from client cart
     * POST /api/commandes/from-cart
     * Body: { "clientId": 1, "vendeurId": 2, "cartItems": [...], "lieuLivraison": "...", "typeEmballage": "..." }
     */
    @PostMapping("/from-cart")
    public ResponseEntity<?> createCommandeFromCart(@RequestBody Map<String, Object> request) {
        try {
            System.out.println("=== CREATE COMMANDE FROM CART ===");
            System.out.println("Request data: " + request);
            System.out.println("Request keys: " + request.keySet());
            System.out.println("Request size: " + request.size());
            
            Long clientId = Long.valueOf(request.get("clientId").toString());
            Long vendeurId = request.get("vendeurId") != null ? Long.valueOf(request.get("vendeurId").toString()) : null;
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cartItems = (List<Map<String, Object>>) request.get("cartItems");
            
            String lieuLivraison = request.get("lieuLivraison") != null ? request.get("lieuLivraison").toString() : null;
            String typeEmballage = request.get("typeEmballage") != null ? request.get("typeEmballage").toString() : "Standard";
            
            System.out.println("ClientId: " + clientId + ", VendeurId: " + vendeurId);
            System.out.println("CartItems: " + cartItems);

            Commande commande = commandeService.createCommandeFromCart(clientId, vendeurId, cartItems, lieuLivraison, typeEmballage);
            System.out.println("Commande created with ID: " + commande.getNumCmd());
            return ResponseEntity.status(HttpStatus.CREATED).body(commande);
        } catch (RuntimeException ex) {
            System.out.println("Error creating commande: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    /**
     * Get commandes ready for delivery (status: en_cours or en_charge)
     * GET /api/commandes/ready-for-delivery
     */
    @GetMapping("/ready-for-delivery")
    public ResponseEntity<?> getCommandesReadyForDelivery() {
        try {
            List<Commande> enCoursOrders = commandeService.getCommandesByStatus("en_cours");
            List<Commande> enChargeOrders = commandeService.getCommandesByStatus("en_charge");
            
            // Combine both lists
            List<Commande> allOrders = new java.util.ArrayList<>(enCoursOrders);
            allOrders.addAll(enChargeOrders);
            
            if (allOrders.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande prête pour livraison trouvée");
            }
            return ResponseEntity.ok(allOrders);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Get commandes by status (for delivery management)
     * GET /api/commandes/etat/{status}
     */
    @GetMapping("/etat/{status}")
    public ResponseEntity<?> getCommandesByStatus(@PathVariable String status) {
        try {
            List<Commande> commandes = commandeService.getCommandesByStatus(status);
            if (commandes.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucune commande trouvée avec le statut: " + status);
            }
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Simple frontend-friendly endpoint to create order
     * Supports both logged-in users (with clientId) and guest users (with guestInfo)
     * POST /api/commandes/frontend
     */
    @PostMapping("/frontend")
    public ResponseEntity<?> createOrderFromFrontend(@RequestBody Map<String, Object> request) {
        try {
            System.out.println("=== CREATE ORDER FROM FRONTEND ===");
            System.out.println("Request: " + request);
            System.out.println("Request keys: " + request.keySet());
            
            Long clientId = null;
            Map<String, Object> guestInfo = null;
            
            // Check if this is a logged-in user (clientId) or guest user (guestInfo)
            Object clientIdObj = request.get("clientId");
            Object guestInfoObj = request.get("guestInfo");
            
            if (clientIdObj != null) {
                // Logged-in user flow
                try {
                    clientId = Long.valueOf(clientIdObj.toString());
                    System.out.println("Processing order for logged-in user ID: " + clientId);
                } catch (NumberFormatException e) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid clientId format: " + clientIdObj);
                }
            } else if (guestInfoObj != null && guestInfoObj instanceof Map) {
                // Guest user flow
                @SuppressWarnings("unchecked")
                Map<String, Object> guestData = (Map<String, Object>) guestInfoObj;
                guestInfo = guestData;
                System.out.println("Processing order for guest user: " + guestInfo);
                
                // Validate required guest fields
                if (guestInfo.get("nom") == null || guestInfo.get("prenom") == null || 
                    guestInfo.get("telephone") == null || guestInfo.get("adresse") == null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Missing required guest information (nom, prenom, telephone, adresse)");
                }
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Either clientId (for logged-in user) or guestInfo (for guest user) is required");
            }
            
            String lieuLivraison = request.get("lieuLivraison") != null ? 
                request.get("lieuLivraison").toString() : "Commande depuis frontend";
            String typeEmballage = request.get("typeEmballage") != null ? 
                request.get("typeEmballage").toString() : "Standard";
            
            // Override lieuLivraison with guest address if available
            if (guestInfo != null && guestInfo.get("adresse") != null) {
                lieuLivraison = guestInfo.get("adresse").toString();
            }
            
            // Check if cart items exist
            Object cartItemsObj = request.get("cartItems");
            
            if (cartItemsObj != null && cartItemsObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> cartItems = (List<Map<String, Object>>) cartItemsObj;
                
                if (!cartItems.isEmpty()) {
                    System.out.println("Creating order with " + cartItems.size() + " cart items");
                    System.out.println("Cart items: " + cartItems);
                    try {
                        if (clientId != null) {
                            // Logged-in user flow
                            Commande commande = commandeService.createCommandeFromCart(
                                clientId, null, cartItems, lieuLivraison, typeEmballage);
                            System.out.println("Created cart order for user ID " + clientId + ": " + commande.getNumCmd());
                            return ResponseEntity.status(HttpStatus.CREATED).body(commande);
                        } else {
                            // Guest user flow - create with guest info
                            Commande commande = commandeService.createCommandeFromCartForGuest(
                                guestInfo, cartItems, lieuLivraison, typeEmballage);
                            System.out.println("Created cart order for guest: " + commande.getNumCmd());
                            return ResponseEntity.status(HttpStatus.CREATED).body(commande);
                        }
                    } catch (Exception cartEx) {
                        System.out.println("Cart creation failed: " + cartEx.getMessage());
                        cartEx.printStackTrace();
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Cart order creation failed: " + cartEx.getMessage());
                    }
                }
            }
            
            // Fallback to simple order
            System.out.println("Creating simple order (no cart items)");
            if (clientId != null) {
                Commande commande = commandeService.createCommande(
                    clientId, null, null, lieuLivraison, typeEmballage);
                return ResponseEntity.status(HttpStatus.CREATED).body(commande);
            } else {
                // For guest users, we need cart items - simple orders not supported for guests
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Guest orders require cart items");
            }

            
        } catch (Exception ex) {
            System.out.println("Frontend order creation error: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Erreur: " + ex.getMessage());
        }
    }

    /**
     * Confirm commande by vendor
     * PUT /api/commandes/{id}/confirm
     * Body: { "vendeurId": 2, "notes": "..." }
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmCommande(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long vendeurId = Long.valueOf(request.get("vendeurId").toString());
            String notes = request.get("notes") != null ? request.get("notes").toString() : null;

            Commande commande = commandeService.confirmCommande(id, vendeurId, notes);
            return ResponseEntity.ok(commande);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    /**
     * Get pending commandes for vendor
     * GET /api/commandes/vendor/{vendeurId}/pending
     */
    @GetMapping("/vendor/{vendeurId}/pending")
    public ResponseEntity<?> getPendingCommandesForVendeur(@PathVariable Long vendeurId) {
        try {
            List<Commande> commandes = commandeService.getPendingCommandesForVendeur(vendeurId);
            return ResponseEntity.ok(commandes);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    // Méthode supprimée car en doublon avec getCommandesByClientId

    /**
     * Test endpoint to create a simple commande
     * POST /api/commandes/test-create
     */
    @PostMapping("/test-create")
    public ResponseEntity<?> testCreateCommande(@RequestBody Map<String, Object> request) {
        try {
            System.out.println("=== TEST CREATE COMMANDE ===");
            System.out.println("Request data: " + request);
            
            Long clientId = Long.valueOf(request.get("clientId").toString());
            
            Commande commande = commandeService.createCommande(clientId, null, null, "Test Location", "Standard");
            System.out.println("Test commande created with ID: " + commande.getNumCmd());
            return ResponseEntity.status(HttpStatus.CREATED).body(commande);
        } catch (RuntimeException ex) {
            System.out.println("Error creating test commande: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    /**
     * Cancel commande
     * PUT /api/commandes/{id}/cancel
     * Body: { "reason": "..." }
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelCommande(@PathVariable Long id, @RequestBody(required = false) Map<String, String> request) {
        try {
            String reason = request != null ? request.get("reason") : null;
            Commande commande = commandeService.cancelCommande(id, reason);
            return ResponseEntity.ok(commande);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @GetMapping("/debug-list")
    public ResponseEntity<?> debugList() {
        try {
            List<Commande> commandes = commandeService.getAllCommandes();
            List<Map<String, Object>> result = new java.util.ArrayList<>();
            for (Commande c : commandes) {
                Map<String, Object> m = new java.util.HashMap<>();
                m.put("id", c.getNumCmd());
                m.put("etat", c.getEtatCmd());
                m.put("client_id", c.getClient() != null ? c.getClient().getId() : null);
                result.add(m);
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}