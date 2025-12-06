package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Component;
import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.repository.ComponentRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import com.elmarche.elmarche.repository.EspeceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final ProduitRepository produitRepository;
    private final EspeceRepository especeRepository;

    /**
     * Create a new component
     */
    public Component createComponent(Component component) {
        // Validate produit exists
        if (component.getProduit() == null || component.getProduit().getNumPd() == null) {
            throw new IllegalArgumentException("Le produit est obligatoire");
        }

        Produit produit = produitRepository.findById(component.getProduit().getNumPd())
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));

        // Validate espece exists
        if (component.getEspece() == null || component.getEspece().getIdEspece() == null) {
            throw new IllegalArgumentException("L'espèce est obligatoire");
        }

        Espece espece = especeRepository.findById(component.getEspece().getIdEspece())
                .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée"));

        // Validate quantity
        if (component.getQte() == null || component.getQte() <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }

        // Validate unite
        if (component.getUnite() == null || component.getUnite().trim().isEmpty()) {
            throw new IllegalArgumentException("L'unité est obligatoire");
        }

        // Check if component already exists for this produit and espece
        Optional<Component> existing = componentRepository.findByProduitAndEspece(produit, espece);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Un composant existe déjà pour ce produit et cette espèce");
        }

        component.setProduit(produit);
        component.setEspece(espece);

        Component savedComponent = componentRepository.save(component);
        
        // Synchronize product stock after creating component
        synchronizeProductStock(produit.getNumPd());
        
        return savedComponent;
    }

    /**
     * Create a component with IDs (more convenient)
     */
    public Component createComponent(Long produitId, Long especeId, String unite, Double qte) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));

        Espece espece = especeRepository.findById(especeId)
                .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée avec l'ID: " + especeId));

        if (qte == null || qte <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }

        if (unite == null || unite.trim().isEmpty()) {
            throw new IllegalArgumentException("L'unité est obligatoire");
        }

        // Check if component already exists
        Optional<Component> existing = componentRepository.findByProduitAndEspece(produit, espece);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Un composant existe déjà pour ce produit et cette espèce");
        }

        Component component = Component.builder()
                .produit(produit)
                .espece(espece)
                .unite(unite)
                .qte(qte)
                .build();

        Component savedComponent = componentRepository.save(component);
        
        // Synchronize product stock after creating component
        synchronizeProductStock(produitId);
        
        return savedComponent;
    }

    /**
     * Get all components
     */
    @Transactional(readOnly = true)
    public List<Component> getAllComponents() {
        return componentRepository.findAll();
    }

    /**
     * Get components with stock available (quantity > 0)
     */
    @Transactional(readOnly = true)
    public List<Component> getComponentsWithStock() {
        return componentRepository.findByQteGreaterThan(0.0);
    }

    /**
     * Get component by ID
     */
    @Transactional(readOnly = true)
    public Optional<Component> getComponentById(Long id) {
        return componentRepository.findById(id);
    }

    /**
     * Get component by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Component getComponentByIdOrThrow(Long id) {
        return componentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Composant non trouvé avec l'ID: " + id));
    }

    /**
     * Get all components for a produit
     */
    @Transactional(readOnly = true)
    public List<Component> getComponentsByProduitId(Long produitId) {
        return componentRepository.findByProduitNumPd(produitId);
    }

    /**
     * Get all components for an espece
     */
    @Transactional(readOnly = true)
    public List<Component> getComponentsByEspeceId(Long especeId) {
        return componentRepository.findByEspeceIdEspece(especeId);
    }

    /**
     * Find specific component by produit and espece
     */
    @Transactional(readOnly = true)
    public Optional<Component> findByProduitAndEspece(Long produitId, Long especeId) {
        return componentRepository.findByProduitNumPdAndEspeceIdEspece(produitId, especeId);
    }

    /**
     * Get components by unite
     */
    @Transactional(readOnly = true)
    public List<Component> getComponentsByUnite(String unite) {
        return componentRepository.findByUniteIgnoreCase(unite);
    }

    /**
     * Get components by produit and unite
     */
    @Transactional(readOnly = true)
    public List<Component> getComponentsByProduitAndUnite(Long produitId, String unite) {
        return componentRepository.findByProduitNumPdAndUnite(produitId, unite);
    }

    /**
     * Calculate total quantity for a produit (sum of all components)
     */
    @Transactional(readOnly = true)
    public Double calculateTotalQuantityForProduit(Long produitId) {
        Double total = componentRepository.calculateTotalQuantityForProduit(produitId);
        return total != null ? total : 0.0;
    }

    /**
     * Calculate quantity for a specific espece in a produit
     */
    @Transactional(readOnly = true)
    public Double calculateQuantityForEspeceInProduit(Long produitId, Long especeId) {
        Double quantity = componentRepository.calculateQuantityForEspeceInProduit(produitId, especeId);
        return quantity != null ? quantity : 0.0;
    }

    /**
     * Update a component
     */
    public Component updateComponent(Long id, Component updatedComponent) {
        Component existingComponent = getComponentByIdOrThrow(id);

        // Update produit if provided
        if (updatedComponent.getProduit() != null && updatedComponent.getProduit().getNumPd() != null) {
            Produit produit = produitRepository.findById(updatedComponent.getProduit().getNumPd())
                    .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé"));
            existingComponent.setProduit(produit);
        }

        // Update espece if provided
        if (updatedComponent.getEspece() != null && updatedComponent.getEspece().getIdEspece() != null) {
            Espece espece = especeRepository.findById(updatedComponent.getEspece().getIdEspece())
                    .orElseThrow(() -> new IllegalArgumentException("Espèce non trouvée"));
            existingComponent.setEspece(espece);
        }

        // Update unite
        if (updatedComponent.getUnite() != null && !updatedComponent.getUnite().trim().isEmpty()) {
            existingComponent.setUnite(updatedComponent.getUnite());
        }

        // Update quantity
        if (updatedComponent.getQte() != null) {
            if (updatedComponent.getQte() < 0) {
                throw new IllegalArgumentException("La quantité doit être supérieure à 0");
            }
            existingComponent.setQte(updatedComponent.getQte());
        }

        Component savedComponent = componentRepository.save(existingComponent);
        
        // Synchronize product stock after updating component
        if (savedComponent.getProduit() != null) {
            synchronizeProductStock(savedComponent.getProduit().getNumPd());
        }
        
        return savedComponent;
    }

    /**
     * Update component quantity and synchronize product stock
     */
    public Component updateQuantity(Long id, Double newQte) {
        if (newQte == null || newQte < 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure ou égale à 0");
        }

        Component component = getComponentByIdOrThrow(id);
        component.setQte(newQte);
        Component savedComponent = componentRepository.save(component);
        
        // Synchronize product stock with total component quantities
        if (savedComponent.getProduit() != null) {
            synchronizeProductStock(savedComponent.getProduit().getNumPd());
        }
        
        return savedComponent;
    }
    
    /**
     * Synchronize product stock quantity with sum of all its component quantities
     */
    @Transactional
    public void synchronizeProductStock(Long produitId) {
        // Calculate total quantity from all components of this product
        Double totalQte = calculateTotalQuantityForProduit(produitId);
        
        // Update product stock quantity
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + produitId));
        
        // Convert Double to Integer (rounding down for safety)
        produit.setStockQuantity(totalQte.intValue());
        produitRepository.save(produit);
    }

    /**
     * Update component unite
     */
    public Component updateUnite(Long id, String newUnite) {
        if (newUnite == null || newUnite.trim().isEmpty()) {
            throw new IllegalArgumentException("L'unité ne peut pas être vide");
        }

        Component component = getComponentByIdOrThrow(id);
        component.setUnite(newUnite);
        return componentRepository.save(component);
    }

    /**
     * Delete a component by ID
     */
    public void deleteComponent(Long id) {
        Component component = getComponentByIdOrThrow(id);
        Long produitId = component.getProduit() != null ? component.getProduit().getNumPd() : null;
        
        componentRepository.deleteById(id);
        
        // Synchronize product stock after deleting component
        if (produitId != null) {
            synchronizeProductStock(produitId);
        }
    }

    /**
     * Delete all components for a produit
     */
    public void deleteAllComponentsForProduit(Long produitId) {
        List<Component> components = componentRepository.findByProduitNumPd(produitId);
        componentRepository.deleteAll(components);
    }

    /**
     * Delete all components for an espece
     */
    public void deleteAllComponentsForEspece(Long especeId) {
        List<Component> components = componentRepository.findByEspeceIdEspece(especeId);
        componentRepository.deleteAll(components);
    }

    /**
     * Check if component exists by ID
     */
    @Transactional(readOnly = true)
    public boolean componentExists(Long id) {
        return componentRepository.existsById(id);
    }

    /**
     * Check if produit has components
     */
    @Transactional(readOnly = true)
    public boolean produitHasComponents(Long produitId) {
        return componentRepository.existsByProduitNumPd(produitId);
    }

    /**
     * Check if espece is used in any component
     */
    @Transactional(readOnly = true)
    public boolean especeIsUsed(Long especeId) {
        return componentRepository.existsByEspeceIdEspece(especeId);
    }

    /**
     * Count components by produit
     */
    @Transactional(readOnly = true)
    public Long countComponentsByProduit(Long produitId) {
        return componentRepository.countByProduitNumPd(produitId);
    }

    /**
     * Count components by espece
     */
    @Transactional(readOnly = true)
    public Long countComponentsByEspece(Long especeId) {
        return componentRepository.countByEspeceIdEspece(especeId);
    }

    /**
     * Get total number of components
     */
    @Transactional(readOnly = true)
    public long getTotalComponents() {
        return componentRepository.count();
    }
}