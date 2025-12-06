package com.elmarche.elmarche.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "produits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long numPd;

    private String type;
    private Double prix;

    @Temporal(TemporalType.DATE)
    private Date dateProduction;

    private String etat;

    // New fields for pack management
    @Builder.Default
    private Integer stockQuantity = 0;
    
    @Builder.Default
    private Boolean isPack = false;
    
    @Builder.Default
    private String description = "";

    // Agent vendeur qui gère ce produit
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "produitsAgent", "commandesAgent", "commandesClient", "livraisons"})
    private User agentVendeur;


    // 🔗 One product can appear in many LigneCommandes
    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LigneCommande> lignesCommandes = new ArrayList<>();

    // 🔗 One product can have multiple multimedia files (images, videos, etc.)
    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Multimedia> multimediaList = new ArrayList<>();

    // 🔗 One product is composed of multiple Components
    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Component> components = new ArrayList<>();
}