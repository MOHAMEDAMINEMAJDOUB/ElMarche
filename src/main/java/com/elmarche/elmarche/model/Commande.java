package com.elmarche.elmarche.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "commandes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long numCmd;

    @Temporal(TemporalType.DATE)
    private Date dateCmd;

    @Temporal(TemporalType.DATE)
    private Date dateLivraisonPrevue;

    @Temporal(TemporalType.DATE)
    private Date dateLivraisonEffectif;

    private String lieuLivraison;
    private String typeEmballage;
    private String etatCmd;
    private Double remise;

    // Client qui a passé la commande
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "commandesClient", "produitsAgent", "commandesAgent", "livraisons", "motDePasse"})
    private User client;

    // Agent qui valide/gère la commande
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "commandesClient", "produitsAgent", "commandesAgent", "livraisons", "motDePasse"})
    private User agentVendeur;

    // Livreur assigné à la commande
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "livreur_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "commandesClient", "produitsAgent", "commandesAgent", "livraisons", "motDePasse"})
    private User livreur;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LigneCommande> lignes = new ArrayList<>();
}