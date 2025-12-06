package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Component;
import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.model.User;
import com.elmarche.elmarche.model.UserRole;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.dto.ProduitWithImagesDTO;
import com.elmarche.elmarche.dto.PackDTO;
import com.elmarche.elmarche.repository.ComponentRepository;
import com.elmarche.elmarche.repository.EspeceRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import com.elmarche.elmarche.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final UserRepository userRepository;
    private final ComponentRepository componentRepository;
    private final EspeceRepository especeRepository;

    /**
     * Create a new produit
     */
    public Produit createProduit(Produit produit) {
        // Validate agent vendeur exists and has correct role
        if (produit.getAgentVendeur() == null || produit.getAgentVendeur().getId() == null) {
            throw new IllegalArgumentException("L'agent vendeur est obligatoire");
        }

        User agent = userRepository.findById(produit.getAgentVendeur().getId())
                .orElseThrow(() -> new IllegalArgumentException("Agent vendeur non trouvé"));

        if (agent.getRole() != UserRole.AGENT_VENDEUR) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
        }

        produit.setAgentVendeur(agent);

        // Validate price
        if (produit.getPrix() == null || produit.getPrix() < 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur ou égal à 0");
        }

        // Set default date production if not provided
        if (produit.getDateProduction() == null) {
            produit.setDateProduction(new Date());
        }

        // Save the product first
        Produit savedProduit = produitRepository.save(produit);
        
        // Find the corresponding espece by type/designation
        Espece espece = especeRepository.findByDesignation(produit.getType()).orElse(null);
        
        // Create a corresponding component entry with default quantity 0
        // Note: This method uses default "kg" unit since no unit parameter is provided
        Component component = Component.builder()
                .produit(savedProduit)
                .espece(espece)
                .unite("kg") // Default unit for this method
                .qte(0.0)
                .build();
        
        componentRepository.save(component);
        
        return savedProduit;
    }

    /**
     * Create a produit with IDs (more convenient)
     * Note: unite parameter is used for component creation, not stored in produit
     */
    public Produit createProduit(Long agentId, String type, Double prix, String unite, String etat) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Agent vendeur non trouvé avec l'ID: " + agentId));

        if (agent.getRole() != UserRole.AGENT_VENDEUR) {
            throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
        }

        if (prix == null || prix < 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur ou égal à 0");
        }

        Produit produit = Produit.builder()
                .agentVendeur(agent)
                .type(type)
                .prix(prix)
                .etat(etat)
                .dateProduction(new Date())
                .build();

        // Save the product first
        Produit savedProduit = produitRepository.save(produit);
        
        // Find the corresponding espece by type/designation
        Espece espece = especeRepository.findByDesignation(type).orElse(null);
        
        // Create a corresponding component entry with default quantity 0
        Component component = Component.builder()
                .produit(savedProduit)
                .espece(espece)
                .unite(unite != null ? unite : "kg") // Use provided unit or default to kg
                .qte(0.0)
                .build();
        
        componentRepository.save(component);
        
        return savedProduit;
    }

    /**
     * Get all produits
     */
    @Transactional(readOnly = true)
    public List<Produit> getAllProduits() {
        return produitRepository.findAll();
    }

    /**
     * Get produit by ID
     */
    @Transactional(readOnly = true)
    public Optional<Produit> getProduitById(Long id) {
        return produitRepository.findById(id);
    }

    /**
     * Get produit by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Produit getProduitByIdOrThrow(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + id));
    }

    /**
     * Get all produits by agent ID
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByAgentId(Long agentId) {
        return produitRepository.findByAgentVendeurId(agentId);
    }

    /**
     * Get produits by type
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByType(String type) {
        return produitRepository.findByTypeIgnoreCase(type);
    }

    /**
     * Get produits by etat
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByEtat(String etat) {
        return produitRepository.findByEtatIgnoreCase(etat);
    }

    /**
     * Get produits by type and etat
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByTypeAndEtat(String type, String etat) {
        return produitRepository.findByTypeAndEtat(type, etat);
    }

    /**
     * Get produits by price range
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByPriceRange(Double minPrice, Double maxPrice) {
        return produitRepository.findByPrixBetween(minPrice, maxPrice);
    }

    /**
     * Get produits by date production range
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByDateProductionRange(Date startDate, Date endDate) {
        return produitRepository.findByDateProductionBetween(startDate, endDate);
    }

    /**
     * Get produits by agent and type
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByAgentAndType(Long agentId, String type) {
        return produitRepository.findByAgentVendeurIdAndType(agentId, type);
    }

    /**
     * Get produits by agent and etat
     */
    @Transactional(readOnly = true)
    public List<Produit> getProduitsByAgentAndEtat(Long agentId, String etat) {
        return produitRepository.findByAgentVendeurIdAndEtat(agentId, etat);
    }

    /**
     * Get fresh products
     */
    @Transactional(readOnly = true)
    public List<Produit> getFreshProducts() {
        return produitRepository.findFreshProducts();
    }

    /**
     * Get available products (price > 0)
     */
    @Transactional(readOnly = true)
    public List<Produit> getAvailableProducts() {
        return produitRepository.findAvailableProducts();
    }

    /**
     * Get all produits ordered by price (ascending)
     */
    @Transactional(readOnly = true)
    public List<Produit> getAllProduitsByPriceAsc() {
        return produitRepository.findAllByOrderByPrixAsc();
    }

    /**
     * Get all produits ordered by price (descending)
     */
    @Transactional(readOnly = true)
    public List<Produit> getAllProduitsByPriceDesc() {
        return produitRepository.findAllByOrderByPrixDesc();
    }

    /**
     * Get all produits ordered by date production (most recent first)
     */
    @Transactional(readOnly = true)
    public List<Produit> getAllProduitsByDateDesc() {
        return produitRepository.findAllByOrderByDateProductionDesc();
    }

    /**
     * Update a produit
     */
    public Produit updateProduit(Long id, Produit updatedProduit) {
        Produit existingProduit = getProduitByIdOrThrow(id);

        // Update agent if provided
        if (updatedProduit.getAgentVendeur() != null && updatedProduit.getAgentVendeur().getId() != null) {
            User agent = userRepository.findById(updatedProduit.getAgentVendeur().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Agent vendeur non trouvé"));

            if (agent.getRole() != UserRole.AGENT_VENDEUR) {
                throw new IllegalArgumentException("L'utilisateur doit avoir le rôle AGENT_VENDEUR");
            }
            existingProduit.setAgentVendeur(agent);
        }

        // Update other fields
        if (updatedProduit.getType() != null) {
            existingProduit.setType(updatedProduit.getType());
        }
        if (updatedProduit.getPrix() != null) {
            if (updatedProduit.getPrix() < 0) {
                throw new IllegalArgumentException("Le prix doit être supérieur ou égal à 0");
            }
            existingProduit.setPrix(updatedProduit.getPrix());
        }
        if (updatedProduit.getDateProduction() != null) {
            existingProduit.setDateProduction(updatedProduit.getDateProduction());
        }
        if (updatedProduit.getEtat() != null) {
            existingProduit.setEtat(updatedProduit.getEtat());
        }

        return produitRepository.save(existingProduit);
    }

    /**
     * Update produit price
     */
    public Produit updatePrice(Long id, Double newPrice) {
        if (newPrice == null || newPrice < 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur ou égal à 0");
        }

        Produit produit = getProduitByIdOrThrow(id);
        produit.setPrix(newPrice);
        return produitRepository.save(produit);
    }

    /**
     * Update produit etat
     */
    public Produit updateEtat(Long id, String newEtat) {
        if (newEtat == null || newEtat.trim().isEmpty()) {
            throw new IllegalArgumentException("L'état ne peut pas être vide");
        }

        Produit produit = getProduitByIdOrThrow(id);
        produit.setEtat(newEtat);
        return produitRepository.save(produit);
    }

    /**
     * Delete a produit by ID
     */
    public void deleteProduit(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new IllegalArgumentException("Produit non trouvé avec l'ID: " + id);
        }
        produitRepository.deleteById(id);
    }

    /**
     * Check if produit exists by ID
     */
    @Transactional(readOnly = true)
    public boolean produitExists(Long id) {
        return produitRepository.existsById(id);
    }

    /**
     * Count produits by agent
     */
    @Transactional(readOnly = true)
    public Long countProduitsByAgent(Long agentId) {
        return produitRepository.countByAgentVendeurId(agentId);
    }

    /**
     * Count produits by type
     */
    @Transactional(readOnly = true)
    public Long countProduitsByType(String type) {
        return produitRepository.countByType(type);
    }

    /**
     * Count produits by etat
     */
    @Transactional(readOnly = true)
    public Long countProduitsByEtat(String etat) {
        return produitRepository.countByEtat(etat);
    }

    /**
     * Get total number of produits
     */
    @Transactional(readOnly = true)
    public long getTotalProduits() {
        return produitRepository.count();
    }

    /**
     * Get all produits with their multimedia (images)
     */
    @Transactional(readOnly = true)
    public List<ProduitWithImagesDTO> getProduitsWithImages() {
        List<Produit> produits = produitRepository.findAll();
        
        return produits.stream().map(produit -> {
            // Force loading of multimedia for each product
            produit.getMultimediaList().size();
            
            // Force loading of components to get espece
            produit.getComponents().size();
            
            // Get the first espece from components (if any)
            Espece espece = null;
            if (!produit.getComponents().isEmpty()) {
                espece = produit.getComponents().get(0).getEspece();
                if (espece != null) {
                    // Force loading of espece multimedia
                    espece.getMultimedia().size();
                }
            }
            
            return ProduitWithImagesDTO.builder()
                .numPd(produit.getNumPd())
                .type(produit.getType())
                .prix(produit.getPrix())
                .dateProduction(produit.getDateProduction())
                .etat(produit.getEtat())
                .agentVendeur(produit.getAgentVendeur())
                .images(produit.getMultimediaList())
                .espece(espece)
                .isPack(produit.getIsPack())
                .stockQuantity(produit.getStockQuantity())
                .description(produit.getDescription())
                .build();
        }).toList();
    }

    /**
     * Get paginated products with images
     */
    @Transactional(readOnly = true)
    public Page<ProduitWithImagesDTO> getProduitsWithImagesPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Produit> produitsPage = produitRepository.findAll(pageable);
        
        return produitsPage.map(produit -> {
            Espece espece = null;
            
            // Load espece if product has components
            if (!produit.getComponents().isEmpty()) {
                espece = produit.getComponents().get(0).getEspece();
                if (espece != null) {
                    // Force loading of espece multimedia
                    espece.getMultimedia().size();
                }
            }
            
            return ProduitWithImagesDTO.builder()
                .numPd(produit.getNumPd())
                .type(produit.getType())
                .prix(produit.getPrix())
                .dateProduction(produit.getDateProduction())
                .etat(produit.getEtat())
                .agentVendeur(produit.getAgentVendeur())
                .images(produit.getMultimediaList())
                .espece(espece)
                .isPack(produit.getIsPack())
                .stockQuantity(produit.getStockQuantity())
                .description(produit.getDescription())
                .build();
        });
    }

    /**
     * Get available products with images (quantity > 0) - paginated
     */
    @Transactional(readOnly = true)
    public Page<ProduitWithImagesDTO> getAvailableProduitsWithImages(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        // Find all products that have components with quantity > 0
        Page<Produit> produitsPage = produitRepository.findProduitsWithAvailableComponents(pageable);
        
        return produitsPage.map(produit -> {
            Espece espece = null;
            List<Component> components = null;
            
            // Load espece if product has components
            if (!produit.getComponents().isEmpty()) {
                // Filter components to only include those with quantity > 0
                var availableComponents = produit.getComponents().stream()
                    .filter(component -> component.getQte() > 0)
                    .toList();
                
                if (!availableComponents.isEmpty()) {
                    // For packs, store all components
                    if (Boolean.TRUE.equals(produit.getIsPack())) {
                        components = availableComponents;
                        // Force loading of multimedia for all especies in pack
                        components.forEach(component -> {
                            if (component.getEspece() != null) {
                                component.getEspece().getMultimedia().size();
                            }
                        });
                    } else {
                        // For single products, use first espece
                        espece = availableComponents.get(0).getEspece();
                        if (espece != null) {
                            // Force loading of espece multimedia
                            espece.getMultimedia().size();
                        }
                    }
                }
            }
            
            return ProduitWithImagesDTO.builder()
                .numPd(produit.getNumPd())
                .type(produit.getType())
                .prix(produit.getPrix())
                .dateProduction(produit.getDateProduction())
                .etat(produit.getEtat())
                .agentVendeur(produit.getAgentVendeur())
                .images(produit.getMultimediaList())
                .espece(espece)
                .isPack(produit.getIsPack())
                .components(components)
                .stockQuantity(produit.getStockQuantity())
                .description(produit.getDescription())
                .build();
        });
    }

    /**
     * Get all available products with images (quantity > 0) - no pagination
     */
    @Transactional(readOnly = true)
    public List<ProduitWithImagesDTO> getAllAvailableProduitsWithImages() {
        List<Produit> produits = produitRepository.findProduitsWithAvailableComponents();
        
        return produits.stream().map(produit -> {
            Espece espece = null;
            List<Component> components = null;
            
            // Load espece if product has components
            if (!produit.getComponents().isEmpty()) {
                // Filter components to only include those with quantity > 0
                var availableComponents = produit.getComponents().stream()
                    .filter(component -> component.getQte() > 0)
                    .toList();
                
                if (!availableComponents.isEmpty()) {
                    // For packs, store all components
                    if (Boolean.TRUE.equals(produit.getIsPack())) {
                        components = availableComponents;
                        // Force loading of multimedia for all especies in pack
                        components.forEach(component -> {
                            if (component.getEspece() != null) {
                                component.getEspece().getMultimedia().size();
                            }
                        });
                    } else {
                        // For single products, use first espece
                        espece = availableComponents.get(0).getEspece();
                        if (espece != null) {
                            // Force loading of espece multimedia
                            espece.getMultimedia().size();
                        }
                    }
                }
            }
            
            return ProduitWithImagesDTO.builder()
                .numPd(produit.getNumPd())
                .type(produit.getType())
                .prix(produit.getPrix())
                .dateProduction(produit.getDateProduction())
                .etat(produit.getEtat())
                .agentVendeur(produit.getAgentVendeur())
                .images(produit.getMultimediaList())
                .espece(espece)
                .isPack(produit.getIsPack())
                .components(components)
                .stockQuantity(produit.getStockQuantity())
                .description(produit.getDescription())
                .build();
        }).toList();
    }

    /**
     * Get total count of products
     */
    @Transactional(readOnly = true)
    public long getTotalProductsCount() {
        return produitRepository.count();
    }

    /**
     * Create a new pack with multiple especies
     */
    public Produit createPack(String type, Double prix, String description, 
                             Long agentId, Integer stockQuantity, List<Long> especeIds) {
        if (especeIds == null || especeIds.isEmpty()) {
            throw new IllegalArgumentException("Un pack doit contenir au moins une espèce");
        }
        
        // Validate agent exists
        User agent = null;
        if (agentId != null) {
            agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé"));
        }

        // Create the pack product
        Produit pack = Produit.builder()
                .type(type)
                .prix(prix)
                .description(description != null ? description : "")
                .stockQuantity(stockQuantity != null ? stockQuantity : 0)
                .isPack(true)
                .dateProduction(new Date())
                .etat("disponible")
                .agentVendeur(agent)
                .build();

        // Save pack first to get ID
        Produit savedPack = produitRepository.save(pack);

        // Create components for each espece with fixed quantity = 1
        int displayOrder = 1;
        for (Long especeId : especeIds) {
            Espece espece = especeRepository.findById(especeId)
                    .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée: " + especeId));

            Component component = Component.builder()
                    .produit(savedPack)
                    .espece(espece)
                    .qte(1.0) // Fixed quantity for packs
                    .unite("unité")
                    .displayOrder(displayOrder++)
                    .build();

            componentRepository.save(component);
        }

        return savedPack;
    }

    /**
     * Update especies in an existing pack
     */
    public Produit updatePackEspecies(Long packId, List<Long> especeIds) {
        Produit pack = getProduitByIdOrThrow(packId);
        
        if (Boolean.FALSE.equals(pack.getIsPack())) {
            throw new IllegalArgumentException("Le produit n'est pas un pack");
        }
        
        if (especeIds == null || especeIds.isEmpty()) {
            throw new IllegalArgumentException("Un pack doit contenir au moins une espèce");
        }

        // Remove existing components
        componentRepository.deleteAll(pack.getComponents());

        // Create new components
        int displayOrder = 1;
        for (Long especeId : especeIds) {
            Espece espece = especeRepository.findById(especeId)
                    .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée: " + especeId));

            Component component = Component.builder()
                    .produit(pack)
                    .espece(espece)
                    .qte(1.0) // Fixed quantity for packs
                    .unite("unité")
                    .displayOrder(displayOrder++)
                    .build();

            componentRepository.save(component);
        }

        return pack;
    }

    /**
     * Get all especies in a pack with their display order
     */
    @Transactional(readOnly = true)
    public List<Component> getPackEspecies(Long produitId) {
        Produit produit = getProduitByIdOrThrow(produitId);
        if (Boolean.FALSE.equals(produit.getIsPack())) {
            throw new IllegalArgumentException("Product is not a pack");
        }
        
        return produit.getComponents().stream()
            .sorted((c1, c2) -> {
                Integer order1 = c1.getDisplayOrder() != null ? c1.getDisplayOrder() : Integer.MAX_VALUE;
                Integer order2 = c2.getDisplayOrder() != null ? c2.getDisplayOrder() : Integer.MAX_VALUE;
                return order1.compareTo(order2);
            })
            .toList();
    }

    /**
     * Check if a product is available (has stock)
     */
    @Transactional(readOnly = true)
    public boolean isProductAvailable(Long produitId) {
        Produit produit = getProduitByIdOrThrow(produitId);
        return produit.getStockQuantity() != null && produit.getStockQuantity() > 0;
    }

    /**
     * Update stock quantity for a product
     */
    public Produit updateStock(Long produitId, Integer newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        
        Produit produit = getProduitByIdOrThrow(produitId);
        produit.setStockQuantity(newStock);
        return produitRepository.save(produit);
    }

    /**
     * Decrease stock after order
     */
    public Produit decreaseStock(Long produitId, Integer quantity) {
        Produit produit = getProduitByIdOrThrow(produitId);
        Integer currentStock = produit.getStockQuantity() != null ? produit.getStockQuantity() : 0;
        
        if (currentStock < quantity) {
            throw new IllegalStateException("Insufficient stock. Available: " + currentStock + ", Requested: " + quantity);
        }
        
        produit.setStockQuantity(currentStock - quantity);
        return produitRepository.save(produit);
    }

    /**
     * Get all pack products
     */
    @Transactional(readOnly = true)
    public List<Produit> getAllPacks() {
        return produitRepository.findAllPacks();
    }

    /**
     * Get all single-species products
     */
    @Transactional(readOnly = true)
    public List<Produit> getSingleSpeciesProducts() {
        return produitRepository.findAllSingleSpeciesProducts();
    }

    /**
     * Get pack details with all especies information
     */
    @Transactional(readOnly = true)
    public PackDTO getPackDetails(Long packId) {
        Produit pack = getProduitByIdOrThrow(packId);
        if (Boolean.FALSE.equals(pack.getIsPack())) {
            throw new IllegalArgumentException("Product is not a pack");
        }

        List<PackDTO.PackEspeceDTO> especies = pack.getComponents().stream()
            .sorted((c1, c2) -> {
                Integer order1 = c1.getDisplayOrder() != null ? c1.getDisplayOrder() : Integer.MAX_VALUE;
                Integer order2 = c2.getDisplayOrder() != null ? c2.getDisplayOrder() : Integer.MAX_VALUE;
                return order1.compareTo(order2);
            })
            .map(component -> {
                Espece espece = component.getEspece();
                return PackDTO.PackEspeceDTO.builder()
                    .especeId(espece.getId())
                    .especeNom(espece.getNom())
                    .especeDescription(espece.getDescription())
                    .displayOrder(component.getDisplayOrder())
                    .especeImages(espece.getMultimedia())
                    .build();
            })
            .toList();

        return PackDTO.builder()
            .numPd(pack.getNumPd())
            .type(pack.getType())
            .prix(pack.getPrix())
            .dateProduction(pack.getDateProduction())
            .etat(pack.getEtat())
            .description(pack.getDescription())
            .stockQuantity(pack.getStockQuantity())
            .isPack(pack.getIsPack())
            .agentVendeur(pack.getAgentVendeur())
            .images(pack.getMultimediaList())
            .especies(especies)
            .build();
    }

    /**
     * Get all available packs with details
     */
    @Transactional(readOnly = true)
    public List<PackDTO> getAvailablePacksWithDetails() {
        return produitRepository.findAvailableProducts().stream()
            .filter(p -> Boolean.TRUE.equals(p.getIsPack()))
            .map(pack -> getPackDetails(pack.getNumPd()))
            .toList();
    }

    /**
     * Find packs containing a specific espece
     */
    @Transactional(readOnly = true)
    public List<Produit> findPacksContainingEspece(Long especeId) {
        return produitRepository.findPacksContainingEspece(especeId);
    }

    /**
     * Create a pack with custom quantities for each species
     * components: List of {especeId, quantity, unite}
     */
    public Produit createPack(String type, Double prix, String description, 
                             Integer stockQuantity, List<Map<String, Object>> components, Long agentId) {
        if (components == null || components.isEmpty()) {
            throw new IllegalArgumentException("Un pack doit contenir au moins un composant");
        }
        
        // Validate agent exists
        User agent = null;
        if (agentId != null) {
            agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new IllegalArgumentException("Agent non trouvé"));
        }

        // Create the pack product
        Produit pack = Produit.builder()
                .type(type)
                .prix(prix)
                .description(description != null ? description : "")
                .stockQuantity(stockQuantity != null ? stockQuantity : 0)
                .isPack(true)
                .dateProduction(new Date())
                .etat("disponible")
                .agentVendeur(agent)
                .build();

        // Save pack first to get ID
        Produit savedPack = produitRepository.save(pack);

        // Create components for each espece with specified quantities
        int displayOrder = 1;
        for (Map<String, Object> componentData : components) {
            Long especeId = Long.valueOf(componentData.get("especeId").toString());
            Double quantity = Double.valueOf(componentData.get("quantity").toString());
            String unite = componentData.get("unite") != null ? 
                          componentData.get("unite").toString() : "pièce";

            Espece espece = especeRepository.findById(especeId)
                    .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée: " + especeId));

            Component component = Component.builder()
                    .produit(savedPack)
                    .espece(espece)
                    .qte(quantity)
                    .unite(unite)
                    .displayOrder(displayOrder++)
                    .build();

            componentRepository.save(component);
        }

        return savedPack;
    }
}